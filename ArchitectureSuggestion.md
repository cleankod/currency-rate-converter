1. Missing Error Handling Layer / Exception Strategy

    Currently, exceptions are handled directly in controllers.
    Add a global exception handler using @ControllerAdvice
2. Weak Logging and Observability

   Add logging to the use case layer (with info for flow and debug for data).

3. Currency Conversion Logic Coupling

    FindAccountAndConvertCurrencyUseCase mixes query + business logic (conversion).    
    Extract currency conversion logic into a dedicated service.
    Ensure it’s used by the use case layer, not controllers.

4. Lack of Configuration Layer

     You’re missing a clear configuration layer for bean wiring

5. Keep controllers thin, 
6. use DTOs, 
7. centralize exception handling, 
8. unify naming, 
