package lcws.employee_service.entity;

import lombok.Data;

@Data
public class EmployeeEvent {

    private Long id;
    private String name;
    private String status;
}
