INSERT INTO dictionary.operator (operator_name)
VALUES ( 'Vodafone' ), ('Київстар'), ('lifecell');

INSERT INTO dictionary.card_status (status_id, status_name)
VALUES ( 1, 'Нова' ),
       ( 2, 'Активована' ),
       ( 3, 'Використовується' ),
       ( 4, 'Резерв' ),
       ( 5, 'Заблокована' ),
       ( 6, 'Деактивована' );

INSERT INTO dbo.tariff (tariff_id, tariff_name, current_price, operator_id)
VALUES ( 1, 'Default', 0.00, 1 );

