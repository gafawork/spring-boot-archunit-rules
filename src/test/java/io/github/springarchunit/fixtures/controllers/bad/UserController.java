package io.github.springarchunit.fixtures.controllers.bad;

import org.springframework.web.bind.annotation.RestController;

// Erro clássico: "/users" vira o nome do bean, não o path
@RestController("/users")
public class UserController {
}
