package coms309;

/**
 * Controller used to showcase what happens when an exception is thrown
 *
 * @author Vivek Bengre
 */
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ExceptionController {
    @RequestMapping(method = RequestMethod.GET, path = "/boom")
    public String triggerException() {
        throw new RuntimeException("Hardware inventory system encountered an unexpected error - component not found in quantum storage!");
    }
}
