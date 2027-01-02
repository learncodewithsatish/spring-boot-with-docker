# Dockerizing a Spring Boot Employee Service

This guide explains what Docker is, which problems it solves, and how to
package and run a Spring Boot application using a `Dockerfile` and
`docker-compose.yml`.

## 1. What is Docker?

**Docker is a platform that packages an application and the components
it needs to run into a lightweight, portable unit called a container.**

A container includes the application, its runtime, and the required
libraries or dependencies. This helps the application run consistently
across different environments, such as a developer's laptop, a test
server, and production.

### What problem does Docker solve?

Without Docker, an application may work on one machine but fail on
another because of differences in Java versions, installed libraries,
environment variables, or system configuration. This is commonly
described as the **"it works on my machine" problem**.

Docker helps solve this by:

-   **Consistent environments:** Run the application with the same
    runtime and configuration across environments.
-   **Dependency isolation:** Keep an application's runtime and
    dependencies isolated from other applications on the host.
-   **Portability:** Build an image once and run it on any compatible
    machine that has Docker.
-   **Faster setup:** Developers do not need to manually install and
    configure every application dependency on their machines.
-   **Simpler deployment:** Package the application as an image and run
    it as a container.

> **Image vs. Container:** A Docker image is the packaged template
> containing the application and its runtime. A container is a running
> instance created from that image.

## 2. Project Configuration

This example uses:

-   A Spring Boot application packaged as a JAR.
-   Java 17 runtime.
-   MySQL running on the host machine.
-   Docker Compose to configure and start the application container.

## 3. Dockerfile

A `Dockerfile` contains instructions for building a Docker image.

``` dockerfile
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Explanation of each instruction

  ------------------------------------------------------------------------------
  Instruction                                Explanation
  ------------------------------------------ -----------------------------------
  `FROM eclipse-temurin:17-jre-alpine`       Uses an Eclipse Temurin image with
                                             Java 17 JRE on Alpine Linux as the
                                             base image. The JRE is sufficient
                                             to run the packaged Spring Boot
                                             JAR; a full JDK is generally not
                                             required inside this runtime image.

  `WORKDIR /app`                             Sets `/app` as the working
                                             directory inside the image.
                                             Subsequent commands run relative to
                                             this directory unless another path
                                             is specified.

  `COPY target/*.jar app.jar`                Copies the JAR file generated in
                                             the project's `target` directory
                                             into the image and names it
                                             `app.jar`. Build the Spring Boot
                                             JAR before building the Docker
                                             image.

  `EXPOSE 8081`                              Documents that the application
                                             listens on port `8081` inside the
                                             container. It does not publish the
                                             port to the host by itself.

  `ENTRYPOINT ["java", "-jar", "app.jar"]`   Defines the command that runs when
                                             the container starts. It launches
                                             the Spring Boot application using
                                             Java.
  ------------------------------------------------------------------------------

## 4. docker-compose.yml

Docker Compose lets you define and run one or more containers using a
YAML configuration file.

``` yaml
services:
  employee-service:
    image: employee-service:latest
    container_name: employee-service

    ports:
      - "8081:8081"

    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://host.docker.internal:3306/2026
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: test
```

### Explanation of each part

  ------------------------------------------------------------------------
  Configuration                        Explanation
  ------------------------------------ -----------------------------------
  `services:`                          Defines the services (containers)
                                       that Docker Compose should manage.
                                       This file defines one service.

  `employee-service:`                  The Compose service name. You use
                                       this name when running Compose
                                       commands for this service.

  `image: employee-service:latest`     Tells Compose which Docker image to
                                       use for the container. The `latest`
                                       part is the image tag; it is not
                                       automatically a guarantee that the
                                       image is the newest build.

  `container_name: employee-service`   Assigns a fixed name to the created
                                       container, making it easier to
                                       identify in Docker commands.

  `ports:`                             Defines port mapping between the
                                       host machine and the container.

  `"8081:8081"`                        Maps host port `8081` to container
                                       port `8081`, so the application can
                                       be accessed at
                                       `http://localhost:8081`.

  `environment:`                       Supplies environment variables to
                                       the application inside the
                                       container. Spring Boot can read
                                       these to configure its datasource.

  `SPRING_DATASOURCE_URL`              Sets the JDBC URL for the MySQL
                                       database. Here, `2026` is the
                                       database/schema name and MySQL is
                                       expected on port `3306` of the host
                                       machine.

  `SPRING_DATASOURCE_USERNAME`         Sets the database username to
                                       `root`.

  `SPRING_DATASOURCE_PASSWORD`         Sets the database password to
                                       `test`. Use a secure secret or
                                       environment variable for real
                                       deployments rather than committing
                                       credentials to Git.
  ------------------------------------------------------------------------

### Understanding the port mapping

``` yaml
ports:
  - "8081:8081"
```

The format is:

``` text
HOST_PORT:CONTAINER_PORT
```

-   **Host port (`8081`):** The port on your laptop or server.
-   **Container port (`8081`):** The port on which the Spring Boot
    application listens inside the container.

Because both ports are `8081`, you can access the application using:

``` text
http://localhost:8081
```

## 5. Understanding the MySQL Connection

``` yaml
SPRING_DATASOURCE_URL: jdbc:mysql://host.docker.internal:3306/2026
```

-   `jdbc:mysql://` identifies the JDBC connection as a MySQL
    connection.
-   `host.docker.internal` is a hostname Docker Desktop provides so a
    container can reach services running on the host machine.
-   `3306` is the default MySQL port.
-   `2026` is the database/schema name.

**Important:** This configuration assumes MySQL is running directly on
your host machine and is reachable on port `3306`. If MySQL is another
Compose service, use that service name as the database hostname instead.
On Linux, `host.docker.internal` may require an additional host-gateway
mapping, depending on the Docker setup.

## 6. Build and Run the Application

Run these commands from the Spring Boot project root directory.

### Step 1: Build the Spring Boot JAR

Using Maven:

``` bash
./mvnw clean package
```

On Windows Command Prompt or PowerShell:

``` powershell
.\mvnw.cmd clean package
```

This generates the executable JAR in the `target` directory. If your
project does not include the Maven Wrapper, use `mvn clean package`
instead.

### Step 2: Build the Docker image

``` bash
docker build -t employee-service:latest .
```

-   `docker build` builds an image using the Dockerfile.
-   `-t employee-service:latest` gives the image a name and tag.
-   `.` uses the current directory as the build context.

### Step 3: Start the container using Docker Compose

``` bash
docker compose up -d
```

Compose starts the service in detached mode, so the terminal is
available for other commands.

### Step 4: Check the running container

``` bash
docker compose ps
```

Or:

``` bash
docker ps
```

### Step 5: View application logs

``` bash
docker compose logs -f employee-service
```

The `-f` option follows the logs as new entries are written. Press
`Ctrl + C` to stop following the logs; this does not stop the container.

### Step 6: Stop the application

``` bash
docker compose down
```

This stops and removes the containers created by the Compose project. It
does not remove the locally built image unless you explicitly remove it.

## 7. Important Notes

1.  **Build the JAR first:** The Dockerfile copies a JAR from `target/`.
    If no JAR exists, the image build will fail.
2.  **Keep ports consistent:** The Spring Boot server port, Dockerfile
    `EXPOSE` port, and container side of the Compose port mapping should
    agree. If the application uses a different port, update the
    configuration accordingly.
3.  **Protect credentials:** Do not store production database passwords
    directly in a public GitHub repository. Use environment variables,
    an untracked `.env` file, or a secrets manager.
4.  **Database availability:** The Employee Service container can
    connect only if MySQL is running, listening on a reachable
    interface, and configured to accept the connection.
5.  **`EXPOSE` does not publish a port:** The `ports` section in Compose
    is what publishes the container port to the host.

## 8. Quick Architecture Overview

``` text
                 Your Machine (Host)
              +-------------------------+
              |                         |
              |  Browser / API Client   |
              |       localhost:8081    |
              |            |            |
              |            v            |
              |  Docker Container       |
              |  +-------------------+  |
              |  | Employee Service  |  |
              |  | Spring Boot       |  |
              |  | Java 17           |  |
              |  | Port: 8081        |  |
              |  +-------------------+  |
              |            |            |
              +------------|------------+
                           |
                           v
                 MySQL on Host Machine
                    Port: 3306
                 Database: 2026
```

## Conclusion

The `Dockerfile` defines how to package the Spring Boot application into
a Docker image. The `docker-compose.yml` file defines how to run that
image as a container, publish its port, and provide its database
connection settings.

Together, they make it easier to build, configure, and run the Employee
Service in a consistent environment.


## 9. Run the Employee Service Using `docker run` (PowerShell)

You can also start the Employee Service container directly with the `docker run` command, without using Docker Compose.

Run this command in **Windows PowerShell** from any directory where the Docker image is available:

```powershell
docker run -d `
  --name employee-service `
  -p 8081:8081 `
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/2026 `
  -e SPRING_DATASOURCE_USERNAME=root `
  -e SPRING_DATASOURCE_PASSWORD=test `
  employee-service:latest
```

### Explanation of each option

| Option | Explanation |
|---|---|
| `docker run` | Creates and starts a new container from the specified Docker image. |
| `-d` | Runs the container in detached mode, in the background. |
| `--name employee-service` | Assigns the container the name `employee-service`, which you can use in commands to inspect, stop, or remove it. |
| `-p 8081:8081` | Maps port `8081` on your host machine to port `8081` inside the container. |
| `-e SPRING_DATASOURCE_URL=...` | Passes the MySQL JDBC URL to the Spring Boot application as an environment variable. |
| `-e SPRING_DATASOURCE_USERNAME=root` | Sets the MySQL username inside the container's environment. |
| `-e SPRING_DATASOURCE_PASSWORD=test` | Sets the MySQL password inside the container's environment. Avoid putting real credentials directly in commands saved in shell history or shared documentation. |
| `employee-service:latest` | Specifies the Docker image and tag from which the container is created. |

### Why is the backtick (`) used?

In PowerShell, the backtick at the end of a line is the **line-continuation character**. It lets you write one long command across multiple lines for better readability.

Make sure there are no spaces after a trailing backtick; otherwise, PowerShell may not continue the command as expected.

### Useful commands after starting the container

Check whether the container is running:

```powershell
docker ps
```

View the application logs:

```powershell
docker logs -f employee-service
```

Stop the container:

```powershell
docker stop employee-service
```

Start the stopped container again:

```powershell
docker start employee-service
```

Remove the container:

```powershell
docker rm -f employee-service
```

### `docker run` vs. Docker Compose

Both approaches can start the same Employee Service image. Use `docker run` for a quick one-off container; use Docker Compose when you want to keep service configuration in a reusable YAML file, especially when managing multiple services.

**Note:** The `docker run` command expects the `employee-service:latest` image to have already been built. Build it from the project directory with:

```powershell
docker build -t employee-service:latest .
```

The MySQL connection assumptions are the same as in the Docker Compose section: MySQL must be reachable on the host at port `3306`, and the `2026` database/schema must exist.
