package autotests.DuckActionController;

import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import com.consol.citrus.testng.spring.TestNGCitrusSpringSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

import static com.consol.citrus.http.actions.HttpActionBuilder.http;
import static com.consol.citrus.validation.DelegatingPayloadVariableExtractor.Builder.fromBody;

public class DuckActionProperties extends TestNGCitrusSpringSupport {

    private static final String SERVICE_URL = "http://localhost:2222";

    // TODO: SHIFT-AQA-1
    @Test(description = "Проверка свойств утки с четным ID (материал wood)")
    @CitrusTest
    public void verifyEvenIdWithWood(@Optional @CitrusResource TestCaseRunner runner) {
        sendCreateRequest(runner, "brown", 4.20, "wood", "quack", "FIXED");
        captureDuckId(runner);
        assertIdIsEven(runner);
        requestProperties(runner, "${duckId}");
        expectEmptyWoodProperties(runner);
    }

    @Test(description = "Проверка свойств утки с нечетным ID (материал rubber)")
    @CitrusTest
    public void verifyOddIdWithRubber(@Optional @CitrusResource TestCaseRunner runner) {
        sendCreateRequest(runner, "brown", 4.20, "rubber", "quack", "FIXED");
        captureDuckId(runner);
        assertIdIsOdd(runner);
        requestProperties(runner, "${duckId}");
        expectRubberProperties(runner);
    }

    private void sendCreateRequest(TestCaseRunner runner, String color, double height,
                                   String material, String sound, String wingsState) {

        runner.$(http()
                .client(SERVICE_URL)
                .send()
                .post("/api/duck/create")
                .message()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body("{\"color\":\"" + color + "\",\"height\":" + height +
                        ",\"material\":\"" + material + "\",\"sound\":\"" + sound +
                        "\",\"wingsState\":\"" + wingsState + "\"}"));
    }

    private void captureDuckId(TestCaseRunner runner) {
        runner.$(http()
                .client(SERVICE_URL)
                .receive()
                .response(HttpStatus.OK)
                .message()
                .extract(fromBody().expression("$.id", "duckId")));
    }

    private void requestProperties(TestCaseRunner runner, String duckIdValue) {
        runner.$(http()
                .client(SERVICE_URL)
                .send()
                .get("/api/duck/action/properties")
                .queryParam("id", duckIdValue));
    }

    // TODO: SHIFT-AQA-1
    private void expectEmptyWoodProperties(TestCaseRunner runner) {
        runner.$(http()
                .client(SERVICE_URL)
                .receive()
                .response(HttpStatus.OK)
                .message()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body("{\n" +
                        "  \"color\": \"brown\",\n" +
                        "  \"height\": \"@ignore@\",\n" +
                        "  \"material\": \"wood\",\n" +
                        "  \"sound\": \"quack\",\n" +
                        "  \"wingsState\": \"FIXED\"\n" +
                        "}"));
    }

    // Корректный ответ для rubber
    private void expectRubberProperties(TestCaseRunner runner) {
        runner.$(http()
                .client(SERVICE_URL)
                .receive()
                .response(HttpStatus.OK)
                .message()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body("{\n" +
                        "  \"color\": \"brown\",\n" +
                        "  \"height\": \"@ignore@\",\n" +
                        "  \"material\": \"rubber\",\n" +
                        "  \"sound\": \"quack\",\n" +
                        "  \"wingsState\": \"FIXED\"\n" +
                        "}"));
    }

    private void assertIdIsEven(TestCaseRunner runner) {
        runner.run(context -> {
            long idValue = Long.parseLong(context.getVariable("duckId"));
            if (idValue % 2 != 0) {
                throw new RuntimeException(
                        "Ожидался ЧЁТНЫЙ ID для wood, но получен НЕЧЁТНЫЙ: " + idValue
                );
            }
        });
    }

    private void assertIdIsOdd(TestCaseRunner runner) {
        runner.run(context -> {
            long idValue = Long.parseLong(context.getVariable("duckId"));
            if (idValue % 2 == 0) {
                throw new RuntimeException(
                        "Ожидался НЕЧЁТНЫЙ ID для rubber, но получен ЧЁТНЫЙ: " + idValue
                );
            }
        });
    }
}
