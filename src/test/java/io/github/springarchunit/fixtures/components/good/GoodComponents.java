package io.github.springarchunit.fixtures.components.good;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {
    private final OrderService service;
    private final Clock clock; // @Component genérico é permitido

    OrderController(OrderService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }
}

@Service
class OrderService {
    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final PricingService pricing;

    OrderService(OrderRepository orders, CustomerRepository customers, PricingService pricing) {
        this.orders = orders;
        this.customers = customers;
        this.pricing = pricing;
    }
}

@Service
class PricingService {
}

@Repository
class OrderRepository {
    private final AuditRepository audit;

    OrderRepository(AuditRepository audit) {
        this.audit = audit;
    }
}

@Repository
class AuditRepository {
}

// Repositório Spring Data (sem @Repository)
interface CustomerRepository extends org.springframework.data.repository.Repository<Customer, Long> {
}

class Customer {
    Long id;
}

@Component
class Clock {
}

public class GoodComponents {
}
