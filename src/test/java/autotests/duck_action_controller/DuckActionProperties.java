package autotests.DuckActionController;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

public class DuckActionProperties extends DuckActionsClient {

    @Test(description = "Проверка свойств утки с четным ID (материал wood)")
    @CitrusTest
    public void verifyEvenIdWithWood(@Optional @CitrusResource TestCaseRunner runner) {
        BodyCreateDuck duckProperties = new BodyCreateDuck();
        duckProperties.setColor("brown");
        duckProperties.setHeight(4.20);
        duckProperties.setMaterial("wood");
        duckProperties.setSound("quack");
        duckProperties.setWingsState(BodyCreateDuck.WingsState.FIXED);

        String idDuckActual = createDuckIdEvenOrOdd(runner, true, duckProperties);

        showPropertiesDuck(runner, idDuckActual);

        validateResponseResourses(runner, HttpStatus.OK, "DuckActionsTest/validationDuckPropertiesWood.json");
    }

    @Test(description = "Проверка свойств утки с нечетным ID (материал rubber)")
    @CitrusTest
    public void verifyOddIdWithRubber(@Optional @CitrusResource TestCaseRunner runner) {
        BodyCreateDuck duckProperties = new BodyCreateDuck();
        duckProperties.setColor("brown");
        duckProperties.setHeight(4.20);
        duckProperties.setMaterial("rubber");
        duckProperties.setSound("quack");
        duckProperties.setWingsState(BodyCreateDuck.WingsState.FIXED);

        String idDuckActual = createDuckIdEvenOrOdd(runner, false, duckProperties);

        showPropertiesDuck(runner, idDuckActual);

        validateResponseResourses(runner, HttpStatus.OK, "DuckActionsTest/validationDuckPropertiesRubber.json");
    }

    // desiredReminderOfDivision = true -> необходимо четное значение id, desiredReminderOfDivision = false -> нечетное значение id
    private String createDuckIdEvenOrOdd(TestCaseRunner runner, boolean desiredReminderOfDivision, BodyCreateDuck duckProperties) {
        String idDuck;

        do {
            createDuck(runner, duckProperties);
            idDuck = getId(runner);
        } while (checkIdEven(idDuck) != desiredReminderOfDivision);

        return idDuck;
    }
}