Лабораторная работа 4. Многопоточная обработка задач

Описание
Консольное приложение для многопоточной обработки заказов интернет-магазина. Демонстрирует состояние гонки (Race Condition) на общем счётчике, исправленные варианты синхронизации, обработку заказов через ExecutorService и Future, потокобезопасную статистику на ConcurrentHashMap и конвейер «производитель — очередь — потребители» на BlockingQueue.

Цель работы
Получить практические навыки разработки многопоточных приложений на Java, научиться выявлять состояния гонки и обеспечивать корректный доступ к общим данным.

Назначение основных классов
Order	- Неизменяемая модель заказа: id, productId, quantity, unitPrice, totalPrice()
Product	- Товар с остатком; reserve() - атомарная проверка и уменьшение остатка под synchronized
ProcessingResult - Результат обработки: id заказа, признак принятия, сумма
OrderGenerator - Генерация тестовых заказов с фиксированным seed
OrderProcessor - Callable<ProcessingResult> - обработка одного заказа
OrderConsumer	- Потребитель очереди; завершается по poison pill
OrderStatistics	- Потокобезопасная статистика через ConcurrentHashMap.merge()
OrderProcessingService	Два режима: Future и конвейер BlockingQueue
BrokenCounter	Небезопасный value++ - демонстрация Race Condition
VolatileCounter	volatile int value - видимость есть, атомарности нет
SynchronizedCounter	synchronized increment() - взаимное исключение и видимость
AtomicCounter	AtomicInteger.incrementAndGet() - CAS без блокировок
CounterExperiment	Запуск N потоков по M инкрементов, замер времени
Main - Демонстрация всех сценариев и проверка инвариантов
