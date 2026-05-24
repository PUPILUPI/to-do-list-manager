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
import ru.belov.todolistmanager.controller.api.TestBeanApi;

import java.util.UUID;


/**
 * Контроллер для тестирования Spring Bean с различными scope (RequestScope и PrototypeScope).
 * <p>
 * Предоставляет эндпоинты для проверки того, создаются ли новые экземпляры бинов
 * при каждом запросе к ApplicationContext.
 * </p>
 * Эндпоинты:
 * <ul>
 *     <li>/test/request-bean - проверка {@link ru.belov.todolistmanager.bean.RequestScopedBean} </li>
 *     <li>/test/prototype-bean - проверка {@link ru.belov.todolistmanager.bean.PrototypeScopedBean}</li>
 * </ul>
 * <p>
 * Логирует идентификаторы двух последовательных вызовов одного бина
 * и результат их сравнения.
 *<ul>
 *  <li>При получении бина RequestScopedBean внутри контроллера из контекста получаем один и тот же бин</li>
 *  <li>При получении бина PrototypeScopedBean внутри контроллера из контекста получаем разные бины</li>
 *</ul>
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestBeanController implements TestBeanApi {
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
                "Результат проверки PrototypeScopeBean - " + result
        );
    }

    private <T extends AbstractBean> boolean checkBeanScope(Class<T> beanClass) {
        AbstractBean bean1 = applicationContext.getBean(beanClass);
        AbstractBean bean2 = applicationContext.getBean(beanClass);

        UUID id1 = bean1.getId();
        UUID id2 = bean2.getId();
        boolean isEquals = id1.equals(id2);

        log.info("Первый вызов id = {} , второй вызов id = {}", id1, id2);
        log.info("Результат сравнения = {}", isEquals);

        return isEquals;
    }

}
