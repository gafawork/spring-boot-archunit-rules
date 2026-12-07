package io.github.springarchunit.fixtures.components.bad;

import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

// Várias classes top-level no mesmo arquivo (classes aninhadas seriam ignoradas pela regra,
// porque dependências dentro da mesma classe top-level não são verificadas).

@RestController
class OrderController {
    private final OtherController other; // controller -> controller

    OrderController(OtherController other) {
        this.other = other;
    }
}

@RestController
class OtherController {
}

@Service
class OrderService {
    private final OrderController controller; // service -> controller

    OrderService(OrderController controller) {
        this.controller = controller;
    }
}

@Repository
class OrderRepository {
    private final OrderService service; // repository -> service

    OrderRepository(OrderService service) {
        this.service = service;
    }
}

public class BadComponents {
}
