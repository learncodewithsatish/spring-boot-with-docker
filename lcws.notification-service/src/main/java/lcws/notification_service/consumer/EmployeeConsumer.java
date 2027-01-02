package lcws.notification_service.consumer;

import lcws.notification_service.dto.EmployeeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class EmployeeConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "EMPLOYEE_TOPIC", groupId = "EMPLOYEE_GROUP")
    public void consume(String message){
        try{
            EmployeeEvent employeeEvent = objectMapper.readValue(message, EmployeeEvent.class);
            System.out.println(employeeEvent.getId());
            System.out.println(employeeEvent.getName());
            System.out.println(employeeEvent.getStatus());
        } catch (Exception e) {
            System.out.println("Error while processing consumed event");
        }
    }
}
