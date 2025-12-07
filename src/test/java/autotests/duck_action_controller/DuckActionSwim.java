package autotests.duck_action_controller;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

public class DuckActionSwim extends DuckActionsClient {

    // TODO: SHIFT-AQA-3
    @Test(description = "Успешная проверка способности утки плавать при корректном существующем ID")
    @CitrusTest
    public void successSwim(@Optional @CitrusResource TestCaseRunner runner) {
        BodyCreateDuck duckProperties = new BodyCreateDuck();
        duckProperties.setColor("brown");
        duckProperties.setHeight(2.32);
        duckProperties.setMaterial("rubber");
        duckProperties.setSound("quack");
        duckProperties.setWingsState(BodyCreateDuck.WingsState.FIXED);

        createDuck(runner, duckProperties);
        duckSwim(runner, getId(runner));

        // TODO: SHIFT-AQA-4 ({\n \"message\": \"I'm swimming\"\n}")
        validateResponseString(runner, HttpStatus.OK, "{\n \"message\": \"I'm swimming\"\n}");
    }

    @Test(description = "Проверка плавания утки с некорректным или несуществующим ID")
    @CitrusTest
    public void invalidIdSwim(@Optional @CitrusResource TestCaseRunner runner) {
        duckSwim(runner, "808808");

        validateResponseString(runner, HttpStatus.NOT_FOUND, "{\n \"message\": \"Paws are not found ((((\"\n}");
    }
}