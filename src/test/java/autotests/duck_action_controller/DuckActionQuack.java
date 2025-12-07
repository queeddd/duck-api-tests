package autotests.duck_action_controller;

import com.consol.citrus.TestCaseRunner;
import com.consol.citrus.actions.AbstractTestAction;
import com.consol.citrus.annotations.CitrusResource;
import com.consol.citrus.annotations.CitrusTest;
import com.consol.citrus.context.TestContext;
import com.consol.citrus.testng.spring.TestNGCitrusSpringSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

import static com.consol.citrus.http.actions.HttpActionBuilder.http;
import static com.consol.citrus.validation.DelegatingPayloadVariableExtractor.Builder.fromBody;

public class DuckActionQuack extends TestNGCitrusSpringSupport {
    String url = "http://localhost:2222";
    String idDuck;
    String[] parametersIdSound = new String[2];

    @Test(description = "Проверка корректного формирования звука кряканья при нечетном ID и валидных параметрах")
    @CitrusTest
    public void quackDuckWithEvenId(@Optional @CitrusResource TestCaseRunner runner) {
        parametersIdSound = createDuckIdEvenOrOdd(runner, false); // Создаем утку до тех пор, пока не получим требуемый (нечетный) ID
        quackDuck(runner, parametersIdSound[0], 2, 3); // Отправка GET-запроса для проверки кряканья
        String expectedMessage = expectedMessage(parametersIdSound[1], 2, 3); // Формируем ожидаемый звук для сравнения
        validateResponseActiveWingsFly(runner, "{\n" +
                "  \"sound\": \"" + expectedMessage + "\"\n}");
    }
    // TODO: SHIFT-AQA-2
    @Test(description = "Проверка реакции утки на кряканье при четном ID и корректных входных данных")
    @CitrusTest
    public void quackDuckWithOddId(@Optional @CitrusResource TestCaseRunner runner) {
        parametersIdSound = createDuckIdEvenOrOdd(runner, true); // Генерация утки до получения четного ID
        quackDuck(runner, parametersIdSound[0], 2, 3); // Отправка GET-запроса для проверки кряканья
        String expectedMessage = expectedMessage(parametersIdSound[1], 2, 3); // Формируем ожидаемый звук для сравнения
        validateResponseActiveWingsFly(runner, "{\n" +
                "  \"sound\": \"" + expectedMessage + "\"\n}");
    }

    // Создание утки с заданными характеристиками
    public void createDuck(TestCaseRunner runner, String color, double height, String material, String sound, String wingsState) {
        runner.$(
                http()
                        .client(url)
                        .send()
                        .post("/api/duck/create")
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body("{\n" +
                                "\"color\": \"" + color + "\",\n" +
                                "\"height\": " + height + ",\n" +
                                "\"material\": \"" + material + "\",\n" +
                                "\"sound\": \"" + sound + "\",\n" +
                                "\"wingsState\": \"" + wingsState + "\"}"));
    }

    // Извлечение ID только что созданной утки
    public String getIdCreatedDuck(TestCaseRunner runner) {
        final String[] idDuck = new String[1];

        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response()
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .extract(fromBody().expression("$.id", "duckId")));

        runner.run(new AbstractTestAction() {
            @Override
            public void doExecute(TestContext context) {
                idDuck[0] = context.getVariable("duckId");
            }
        });

        return idDuck[0];
    }

    // Проверка: является ли ID четным
    public boolean checkIdEven(String idDuck) {
        return Integer.parseInt(idDuck) % 2 == 0;
    }

    // Создание утки до получения требуемого типа ID (четного или нечетного)
    public String[] createDuckIdEvenOrOdd(TestCaseRunner runner, boolean desiredReminderOfDivision) {
        do {
            createDuck(runner, "brown", 4.0, "rubber", "quack", "ACTIVE");
            idDuck = getIdCreatedDuck(runner);
        } while (checkIdEven(idDuck) != desiredReminderOfDivision);

        return new String[]{idDuck, "quack"};
    }

    // Отправка запроса на кряканье утки
    public void quackDuck(TestCaseRunner runner, String idDuck, int repetitionCount, int soundCount) {
        runner.$(
                http()
                        .client(url)
                        .send()
                        .get("/api/duck/action/quack")
                        .queryParam("id", idDuck)
                        .queryParam("repetitionCount", String.valueOf(repetitionCount))
                        .queryParam("soundCount", String.valueOf(soundCount)));
    }

    // Формирование повторяющегося звука кряканья
    public String generationSingleDuckSound(String soundDuck, int repetitionCount) {
        StringBuilder singleDuckSoundBuilder = new StringBuilder();

        for (int i = 0; i < repetitionCount; i++) {
            if (i > 0) singleDuckSoundBuilder.append("-");
            singleDuckSoundBuilder.append(soundDuck);
        }

        return singleDuckSoundBuilder.toString();
    }

    // Построение ожидаемого звука кряканья (несколько повторений)
    public String expectedMessage(String soundDuck, int repetitionCount, int soundCount) {
        StringBuilder expectedBuilder = new StringBuilder();

        for (int i = 0; i < soundCount; i++) {
            if (i > 0) expectedBuilder.append(", ");
            expectedBuilder.append(generationSingleDuckSound(soundDuck, repetitionCount));
        }

        return expectedBuilder.toString();
    }

    // Проверка корректности ответа сервиса
    public void validateResponseActiveWingsFly(TestCaseRunner runner, String responseMessage) {
        runner.$(
                http()
                        .client(url)
                        .receive()
                        .response(HttpStatus.OK)
                        .message()
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .body(responseMessage));
    }
}