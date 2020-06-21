package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.mapper.EmployeeMapper;
import pl.gut.mateusz.service.EmployeeService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public EmployeeDto saveEmployee(@RequestBody EmployeeDto employeeDto) throws NotFoundCinemaException {
        return employeeMapper
                .employeeToEmployeeDto(employeeService.save(employeeMapper
                        .employeeDtoToEmployee(employeeDto), employeeDto.getCinemaId()));
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#employeeDto.id) || hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping
    public EmployeeDto updateEmployee(@RequestBody EmployeeDto employeeDto) throws NotValidEmployeeException {
        return employeeMapper
                .employeeToEmployeeDto(employeeService.update(employeeMapper.employeeDtoToEmployee(employeeDto)));
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('MANAGER', 'ADMIN')")
    @GetMapping("/{id}")
    public EmployeeDto getEmployeeById(@PathVariable Long id) throws NotFoundEmployeeException {
        return employeeMapper.employeeToEmployeeDto(employeeService.getById(id));
    }

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/list")
    public List<EmployeeDto> getEmployeeList() {
        return employeeMapper
                .listEmployeeToListEmployeeDto(employeeService.getEmployeeList());
    }

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/page")
    public Page<EmployeeDto> getEmployeePage(@RequestParam Integer page, @RequestParam Integer size) {
        return employeeMapper.pageEmployeeToPageEmployeeDto(employeeService.getEmployeePage(PageRequest.of(page, size)));
    }

    // @PutMapping("/password")
    public void resetPassword(@RequestParam String password) {
        employeeService.changePassword(password);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteEmployee(@PathVariable Long id) {
        employeeService.deleteById(id);
    }


    // @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/activation/")
    public void activateEmployeeByAdmin(@RequestParam Long id) {
        employeeService.activateByManager(id);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/deactivation/{id}")
    public void deactivateEmployee(@PathVariable Long id) {
        employeeService.deactivate(id);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/manager-role/{id}")
    public void setManager(@PathVariable Long id) {
        employeeService.setManager(id);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/seller-role/{id}")
    public void setSeller(@PathVariable Long id) {
        employeeService.setSeller(id);
    }
}
