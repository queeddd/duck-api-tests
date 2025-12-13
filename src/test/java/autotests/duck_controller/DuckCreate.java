package autotests.duck_controller;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.actions.AbstractTestAction;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import com.consol.citrus.context.TestContext;
import com.consol.citrus.testng.CitrusParameters;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

import static com.consol.citrus.http.actions.HttpActionBuilder.http;
import static com.consol.citrus.validation.DelegatingPayloadVariableExtractor.Builder.fromBody;

@Epic("Тесты на duck-controller")
@Feature("Параметризированное создание уточки")
@Story("Эндпоинт /api/duck/create")
public class DuckCreate extends DuckActionsClient {
    BodyCreateDuck duckProperties1 = new BodyCreateDuck() {{
        setColor("yellow");
        setHeight(3.75);
        setMaterial("plastic");
        setSound("fifa");
        setWingsState(WingsState.ACTIVE);
    }};
    BodyCreateDuck duckProperties2 = new BodyCreateDuck() {{
        setColor("green");
        setHeight(4.15);
        setMaterial("rubber");
        setSound("quack");
        setWingsState(WingsState.ACTIVE);
    }};
    BodyCreateDuck duckProperties3 = new BodyCreateDuck() {{
        setColor("red");
        setHeight(4.60);
        setMaterial("rubber");
        setSound("gav");
        setWingsState(WingsState.UNDEFINED);
    }};
    BodyCreateDuck duckProperties4 = new BodyCreateDuck() {{
        setColor("blue");
        setHeight(6.22);
        setMaterial("wood");
        setSound("quack");
        setWingsState(WingsState.FIXED);
    }};
    BodyCreateDuck duckProperties5 = new BodyCreateDuck() {{
        setColor("black");
        setHeight(5.80);
        setMaterial("steel");
        setSound("qray");
        setWingsState(WingsState.FIXED);
    }};

    @Test(dataProvider = "duckList", description = "Создание уточек и проверка корректности всех атрибутов")
    @CitrusTest
    @CitrusParameters({"payload", "response", "runner"})
    public void successfulCreateDuck(BodyCreateDuck payload, String response, @Optional @CitrusResource TestCaseRunner runner) {
        createDuck(runner, payload);
        String idDuck = validateResponseCreate(runner, response);

        deleteFromTable(runner,
                "DUCK",
                "ID = " + idDuck);

        selectCheckingDuckById(runner,
                idDuck,
                payload.getColor(),
                payload.getHeight(),
                payload.getMaterial(),
                payload.getSound(),
                payload.getWingsState().name());
    }

    @DataProvider(name = "duckList")
    public Object[][] DuckProvider() {
        return new Object[][]{
                {duckProperties1, "DuckActionsTest/getDuckCreateTest/duckYellowCreate.json", null},
                {duckProperties2, "DuckActionsTest/getDuckCreateTest/duckGreenCreate.json", null},
                {duckProperties3, "DuckActionsTest/getDuckCreateTest/duckRedCreate.json", null},
                {duckProperties4, "DuckActionsTest/getDuckCreateTest/duckBlueCreate.json", null},
                {duckProperties5, "DuckActionsTest/getDuckCreateTest/duckBlackCreate.json", null}
        };
    }
    private String validateResponseCreate(TestCaseRunner runner, String response) {
        runner.$(
                http()
                        .client(duckService)
                        .receive()
                        .response(HttpStatus.OK)
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(new ClassPathResource(response))
                        .extract(fromBody().expression("$.id", "idDuck")));

        final String[] idValue = new String[1];
        runner.run(new AbstractTestAction() {
            @Override
            public void doExecute(TestContext context) {
                idValue[0] = context.getVariable("idDuck");
            }
        });

        return idValue[0];
    }
}