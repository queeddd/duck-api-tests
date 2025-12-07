package autotests.duck_action_controller;

import autotests.clients.DuckActionsClient;
import autotests.payloads.BodyCreateDuck;
import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import org.springframework.http.HttpStatus;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

public class DuckActionQuack extends DuckActionsClient {
    String idDuck;
    String[] parametersIdSound = new String[2];

    @Test(description = "Проверка корректного формирования звука кряканья при нечетном ID и валидных параметрах")
    @CitrusTest
    public void quackDuckWithEvenId(@Optional @CitrusResource TestCaseRunner runner) {
        parametersIdSound = createDuckIdEvenOrOdd(runner, false, "quack");

        quackDuck(runner, parametersIdSound[0], 2, 3);

        String expectedMessage = expectedMessage(parametersIdSound[1], 2, 3);

        validateResponseString(runner, HttpStatus.OK, "{\n  \"sound\": \"" + expectedMessage + "\"\n}");
    }
    // TODO: SHIFT-AQA-2 - при четном ID приходит вместо quack -> moo
    @Test(description = "Проверка реакции утки на кряканье при четном ID и корректных входных данных")
    @CitrusTest
    public void quackDuckWithOddId(@Optional @CitrusResource TestCaseRunner runner) {
        parametersIdSound = createDuckIdEvenOrOdd(runner, true, "quack");

        quackDuck(runner, parametersIdSound[0], 2, 3);

        String expectedMessage = expectedMessage(parametersIdSound[1], 2, 3);

        validateResponseString(runner, HttpStatus.OK, "{\n  \"sound\": \"" + expectedMessage + "\"\n}");
    }

    // desiredReminderOfDivision = true -> необходимо четное значение id, desiredReminderOfDivision = false -> нечетное значение id
    private String[] createDuckIdEvenOrOdd(TestCaseRunner runner, boolean desiredReminderOfDivision, String sound) {
        do {
            BodyCreateDuck duckProperties = new BodyCreateDuck();
            duckProperties.setColor("brown");
            duckProperties.setHeight(4.0);
            duckProperties.setMaterial("rubber");
            duckProperties.setSound(sound);
            duckProperties.setWingsState(BodyCreateDuck.WingsState.ACTIVE);

            createDuck(runner, duckProperties);
            idDuck = getId(runner); // Используем метод getId() из DuckActionsClient
        } while (checkIdEven(idDuck) != desiredReminderOfDivision); // Используем метод checkIdEven() из DuckActionsClient

        return new String[]{idDuck, sound};
    }

    private String generationSingleDuckSound(String soundDuck, int repetitionCount) {
        StringBuilder singleDuckSoundBuilder = new StringBuilder();

        for (int i = 0; i < repetitionCount; i++) {
            if (i > 0) singleDuckSoundBuilder.append("-");
            singleDuckSoundBuilder.append(soundDuck);
        }

        return singleDuckSoundBuilder.toString();
    }

    private String expectedMessage(String soundDuck, int repetitionCount, int soundCount) {
        StringBuilder expectedBuilder = new StringBuilder();

        for (int i = 0; i < soundCount; i++) {
            if (i > 0) expectedBuilder.append(", ");
            expectedBuilder.append(generationSingleDuckSound(soundDuck, repetitionCount));
        }

        return expectedBuilder.toString();
    }
}