package lcws.employee_service.service;

import lcws.employee_service.entity.Employee;
import lcws.employee_service.entity.EmployeeEvent;
import lcws.employee_service.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final KafkaTemplate kafkaTemplate;

    public Employee createEmployee(Employee employee){
        Employee emp = employeeRepository.save(employee);
        EmployeeEvent event = new EmployeeEvent();
        event.setId(emp.getId());
        event.setName(emp.getName());
        event.setStatus("CREATED");
        this.sendNotificationForEmployeeCreation(event, "EMPLOYEE_TOPIC");
        return emp;
    }

    private void sendNotificationForEmployeeCreation(EmployeeEvent event, String topic){
        try{
            System.out.println("Sending event to topic : "+ topic);
            kafkaTemplate.send(topic, event);
            System.out.println("Event sent successfully");
        } catch (Exception e) {
            System.out.println("Error while sending event to topic : "+ topic + "For empId : "+event.getId());
        }

    }

}
