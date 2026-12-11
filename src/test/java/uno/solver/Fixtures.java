package uno.solver;

final class Fixtures {
    static final String KEY = "uno_test_example";

    static final String TASK_READY = "{\"id\":\"0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d20\",\"type\":\"turnstile\","
            + "\"status\":\"ready\",\"solution\":{\"token\":\"uno_test_9f2c41d07a8e4b6c93d15e0a7b2c8f64\"},"
            + "\"createdAt\":\"2026-11-04T12:00:00Z\",\"finishedAt\":\"2026-11-04T12:00:01Z\",\"futureField\":true}";

    static final String TASK_FAILED = "{\"id\":\"0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d21\",\"type\":\"turnstile\","
            + "\"status\":\"failed\",\"error\":{\"code\":\"TASK_TIMEOUT\","
            + "\"message\":\"The task could not be solved in time.\","
            + "\"docs\":\"https://solver.uno/en/docs/errors#task_timeout\",\"requestId\":\"req_test_2\"},"
            + "\"createdAt\":\"2026-11-04T12:00:00Z\",\"finishedAt\":\"2026-11-04T12:02:00Z\"}";

    static final String BALANCE = "{\"balanceMilliCents\":1250000,\"balanceUsd\":\"12.50\",\"currency\":\"USD\"}";

    static final String USAGE = "{\"from\":\"2026-11-01\",\"to\":\"2026-11-04\",\"days\":[{\"type\":\"turnstile\","
            + "\"solved\":120,\"failed\":3,\"costMilliCents\":12000,\"costUsd\":\"0.12\"}]}";

    static final String PLANS = "{\"plans\":[{\"id\":\"0190f1d2-7a3b-7c4d-8e5f-6a7b8c9d0e1f\","
            + "\"name\":\"1 Day Unlimited\",\"kind\":\"unlimited\",\"period\":\"daily\","
            + "\"priceMilliCents\":15000000,\"priceUsd\":\"150.00\",\"discountPct\":0,"
            + "\"finalPriceMilliCents\":15000000,\"finalPriceUsd\":\"150.00\",\"solvesPerMinute\":3500,"
            + "\"threadLimit\":1500,\"rpsLimit\":null,\"dailySolveLimit\":null,\"includedSolves\":0,"
            + "\"allowedTypes\":[\"turnstile\"],\"priority\":0}],\"generatedAt\":\"2026-11-04T12:00:00Z\"}";

    private Fixtures() {
    }
}
