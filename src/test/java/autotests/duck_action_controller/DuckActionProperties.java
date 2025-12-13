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

@Epic("Тесты на duck-actions-controller")
@Feature("Показ характеристик уточки")
@Story("Эндпоинт /api/duck/action/properties")
public class DuckActionProperties extends DuckActionsClient {

    BodyCreateDuck duckProperties = new BodyCreateDuck() {{
        setColor("brown");
        setHeight(4.20); // TODO: SHIFT-AQA-3
        setSound("quack");
        setWingsState(BodyCreateDuck.WingsState.FIXED);
    }};

    @Test(description = "Проверка свойств утки с четным ID (материал wood)")
    @CitrusTest
    public void showPropertiesDuckEvenId(@Optional @CitrusResource TestCaseRunner runner) {
        duckProperties.setMaterial("wood");
        String idDuck = "444";
        createDuckWithDatabase(runner, duckProperties, idDuck);
        showPropertiesDuck(runner, idDuck);
        validateResponseResourses(runner, HttpStatus.OK, "DuckActionsTest/getDuckPropertiesTest/validationDuckPropertiesWood.json"); // TODO: SHIFT-AQA-2
    }

    @Test(description = "Проверка свойств утки с нечетным ID (материал rubber)")
    @CitrusTest
    public void showPropertiesDuckOddId(@Optional @CitrusResource TestCaseRunner runner) {
        duckProperties.setMaterial("rubber");
        String idDuck = "445";
        createDuckWithDatabase(runner, duckProperties, idDuck);
        showPropertiesDuck(runner, idDuck);
        validateResponseResourses(runner, HttpStatus.OK, "DuckActionsTest/getDuckPropertiesTest/validationDuckPropertiesRubber.json");
    }
}