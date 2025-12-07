package autotests.duck_controller;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import autotests.payloads.ResponseMessageDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

public class DuckUpdate extends DuckActionsClient {
    String idDuck;

    @Test(description = "Создание уточки, обновление её параметров (color и height) и проверка ответа сервера")
    @CitrusTest
    public void updateDuckParametersColorHeight(@Optional @CitrusResource TestCaseRunner runner) {
        BodyCreateDuck duckProperties = new BodyCreateDuck();
        duckProperties.setColor("blue");
        duckProperties.setHeight(2.0);
        duckProperties.setMaterial("rubber");
        duckProperties.setSound("quack");
        duckProperties.setWingsState(BodyCreateDuck.WingsState.ACTIVE);

        String changeableColor = "brown";
        double changeableHeight = 2.25;
        String changeableMaterial = "rubber";
        String changeableSound = "quack";
        String changeableWingsState = "ACTIVE";

        createDuck(runner, duckProperties);
        idDuck = getId(runner);
        updateDuck(runner, idDuck, changeableColor, changeableHeight, changeableMaterial, changeableSound, changeableWingsState);

        ResponseMessageDuck expectedResponse = new ResponseMessageDuck();
        expectedResponse.setMessage("Duck with id = " + idDuck + " is updated");

        validateResponsePayload(runner, HttpStatus.OK, expectedResponse);
    }

    @Test(description = "Создание уточки, обновление её параметров (color и sound) и проверка ответа сервера")
    @CitrusTest
    public void updateDuckParametersColorSound(@Optional @CitrusResource TestCaseRunner runner) {
        BodyCreateDuck duckProperties = new BodyCreateDuck();
        duckProperties.setColor("pink");
        duckProperties.setHeight(4.33);
        duckProperties.setMaterial("rubber");
        duckProperties.setSound("quack");
        duckProperties.setWingsState(BodyCreateDuck.WingsState.ACTIVE);

        String changeableColor = "blue";
        double changeableHeight = 4.33;
        String changeableMaterial = "rubber";
        String changeableSound = "quack-quack";
        String changeableWingsState = "ACTIVE";

        createDuck(runner, duckProperties);
        idDuck = getId(runner);
        updateDuck(runner, idDuck, changeableColor, changeableHeight, changeableMaterial, changeableSound, changeableWingsState);

        ResponseMessageDuck expectedResponse = new ResponseMessageDuck();
        expectedResponse.setMessage("Duck with id = " + idDuck + " is updated");

        validateResponsePayload(runner, HttpStatus.OK, expectedResponse);
    }
}