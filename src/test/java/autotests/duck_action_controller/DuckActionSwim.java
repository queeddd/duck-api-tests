package autotests.duck_action_controller;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

import static com.consol.citrus.actions.EchoAction.Builder.echo;
import static com.consol.citrus.container.FinallySequence.Builder.doFinally;

@Epic("Тесты на duck-actions-controller")
@Feature("Плаванье уточки")
@Story("Эндпоинт /api/duck/action/swim")
public class DuckActionSwim extends DuckActionsClient {
    BodyCreateDuck duckProperties = new BodyCreateDuck() {{
        setColor("brown");
        setHeight(2.32);
        setMaterial("rubber");
        setSound("quack");
        setWingsState(BodyCreateDuck.WingsState.ACTIVE);
    }};

    @Test(description = "Успешная проверка способности утки плавать при корректном существующем ID")
    @CitrusTest
    public void successSwim(@Optional @CitrusResource TestCaseRunner runner) {
        String idDuck = "445";
        createDuckWithDatabase(runner, duckProperties, idDuck);
        duckSwim(runner, idDuck);
        // TODO: SHIFT-AQA-3 ({\n \"message\": \"I'm swimming\"\n}")
        validateResponseString(runner, HttpStatus.NOT_FOUND, "{\n \"message\": \"Paws are not found ((((\"\n}");
    }

    @Test(description = "Проверка плавания утки с некорректным или несуществующим ID")
    @CitrusTest
    public void invalidIdSwim(@Optional @CitrusResource TestCaseRunner runner) {
        try {
            databaseUpdate(runner, "DELETE FROM DUCK WHERE ID=808808");
        } catch (Exception e) {
            runner.$(echo("Утка с ID = 808808 не существует"));
        }

        duckSwim(runner, "808808");
        validateResponseString(runner, HttpStatus.NOT_FOUND, "{\n \"message\": \"Paws are not found ((((\"\n}");
    }
}