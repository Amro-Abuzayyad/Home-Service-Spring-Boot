package GRADUATION.GP2.Controllers;

import GRADUATION.GP2.Models.*;
import GRADUATION.GP2.Services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @PostMapping("/customer/signup")
    public String CustomerSignup(@Valid @RequestBody CustomerSignUpDto customerSignUpDto){
        return userService.signUpCustomer(customerSignUpDto);
    }
    @PostMapping("/worker/signup")
    public String workerSignUp(@Valid @RequestBody WorkerSignUpDto workerSignUpDto){
        return userService.signUpWorker(workerSignUpDto);
    }
    @PostMapping("/login")
    public ResponseEntity<?> logIn(@RequestBody CustomerWorkerAdminLoginDto customerWorkerAdminLoginDto){
        return userService.login(customerWorkerAdminLoginDto);
    }
        @PatchMapping("/forgetPassword")
    public String forgetPassword(@Valid@RequestBody CustomerWorkerForgetPassword customerWorkerForgetPassword, HttpServletRequest request){
            return userService.forgetPassword(request,customerWorkerForgetPassword);
    }
    @GetMapping("/getShortToken/{userName}")
    public Map<String, String> getRole(@PathVariable String userName){
        return userService.getShortToken(userName);
    }
    @GetMapping("/encryptPassword")
    public String encryptPassword(@RequestBody CustomerWorkerAdminLoginDto customerWorkerAdminLoginDto){
        return userService.encryptAdminPassword(customerWorkerAdminLoginDto);
    }

}
