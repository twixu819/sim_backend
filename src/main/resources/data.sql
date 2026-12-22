MERGE INTO dictionary.operator (operator_id, operator_name) KEY (operator_id)
    VALUES (1, 'Vodafone'),
           (2, 'Київстар'),
           (3, 'lifecell');

MERGE INTO dictionary.card_status (status_id, status_name) KEY (status_id)
    VALUES (1, 'Нова'),
           (2, 'Активована'),
           (3, 'Використовується'),
           (4, 'Резерв'),
           (5, 'Заблокована'),
           (6, 'Деактивована');

MERGE INTO dbo.tariff (tariff_id, tariff_name, current_price, operator_id) KEY (tariff_id)
    VALUES (1, 'Default', 0.00, 1);