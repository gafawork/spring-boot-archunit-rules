package io.github.springarchunit.fixtures.controllers.good;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userController")
@RequestMapping("/users")
public class UserController {
}

@RestController
class HealthController {
}
