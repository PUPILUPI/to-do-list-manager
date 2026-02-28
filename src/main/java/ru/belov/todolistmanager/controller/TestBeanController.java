package ru.belov.todolistmanager.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.belov.todolistmanager.bean.AbstractBean;
import ru.belov.todolistmanager.bean.PrototypeScopedBean;
import ru.belov.todolistmanager.bean.RequestScopedBean;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestBeanController {
    private final ApplicationContext applicationContext;

    @GetMapping("/request-bean")
    public ResponseEntity<String> showRequestBean() {

        boolean result = checkBeanScope(RequestScopedBean.class);

        return ResponseEntity.ok(
                "Результат проверки RequestScopeBean - " + result
        );
    }

    @GetMapping("/prototype-bean")
    public ResponseEntity<String> showPrototypeBean() {

        boolean result = checkBeanScope(PrototypeScopedBean.class);

        return ResponseEntity.ok(
                "Результат проверки RequestScopeBean - " + result
        );
    }

    private <T extends AbstractBean> boolean checkBeanScope(Class<T> beanClass) {
        AbstractBean bean1 = applicationContext.getBean(beanClass);
        AbstractBean bean2 = applicationContext.getBean(beanClass);

        UUID id1 = bean1.getRequestId();
        UUID id2 = bean2.getRequestId();
        boolean isEquals = id1.equals(id2);

        log.info("Первый вызов id = {} , второй вызов id = {}", id1, id2);
        log.info("Результат сравнения = {}", isEquals);

        return isEquals;
    }

}
