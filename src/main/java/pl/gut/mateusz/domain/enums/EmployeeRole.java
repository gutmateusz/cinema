package pl.gut.mateusz.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EmployeeRole {
    EMPLOYEE("ROLE_EMPLOYEE"),
    SELLER("ROLE_SELLER"),
    MANAGER("ROLE_MANAGER"),
    ADMIN("ROLE_ADMIN");

    private final String strName;
}
