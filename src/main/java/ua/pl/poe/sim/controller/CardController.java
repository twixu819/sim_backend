package ua.pl.poe.sim.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ua.pl.poe.sim.dto.*;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.service.CardService;
import ua.pl.poe.sim.service.reporting.EmissionIDocReport;
import ua.pl.poe.sim.service.validation.CardValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;
    private final CardValidator cardValidator;

    @Autowired
    EmissionIDocReport emissionIDocReport;


    @Operation(summary = "Занесення нової картки в систему")
    @PostMapping("/cards")
    public ResponseEntity<Card> createCard(@RequestBody CardDTO cardDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.saveCard(cardDTO));
    }

    @Operation(summary = "Редагування існуючої картки")
    @PutMapping("/cards")
    public ResponseEntity<CardDTO> updateCard(@RequestBody CardDTO cardDTO) {
        return ResponseEntity.ok(cardService.updateCard(cardDTO));
    }

    @Operation(summary = "Інформація про номери телефонів з файлу")
    @PostMapping(value = "/phone-info/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<PhoneDetailsDTO> inspectPhoneNumbersFromFile(
            @RequestParam("file") MultipartFile file) throws IOException {
        List<PhoneDetailsDTO> results = new ArrayList<>();
        String fileName = file.getOriginalFilename() != null
                ? file.getOriginalFilename().toLowerCase()
                : "";
        if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
            DataFormatter formatter = new DataFormatter();
            try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
                Sheet sheet = workbook.getSheetAt(0);
                for (Row row : sheet) {
                    if (row.getRowNum() == 0) continue;

                    Cell cell = row.getCell(1);
                    if (cell == null) continue;
                    String phone = formatter.formatCellValue(cell).trim();
                    if (!phone.isEmpty()) {
                        results.add(cardValidator.inspectPhoneNumber(phone));
                    }
                }
            }
        } else {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    String phone = line.trim();
                    if (!phone.isEmpty()) {
                        results.add(cardValidator.inspectPhoneNumber(phone));
                    }
                }
            }
        }
        return results;
    }


    @Operation(summary = "Передача картки з бази до філії")
    @PostMapping("/cards/emission")
    public ResponseEntity<CardEmission> emissionCard(@RequestBody CardEmission cardEmission) {
        return ResponseEntity.ok(cardService.emissionCard(cardEmission));
    }

    @Operation(summary = "Пакетна передача карток з бази до філії")
    @PostMapping("/cards/batch-emission")
    public ResponseEntity<BatchCardsEmissionResponseDTO> batchCardsEmission(@RequestBody List<CardEmission> batchOfCards) {
        List<CardEmissionDTO> cardsEmission = cardService.batchCardsEmission(batchOfCards);
        return ResponseEntity.ok(emissionIDocReport.generateEmissionIDocReport(cardsEmission));
    }

    @Operation(summary = "інформація про номер телефону")
    @GetMapping("/phone-info")
    public PhoneDetailsDTO getPhoneInfo(@RequestParam String phone) {
        return cardValidator.inspectPhoneNumber(phone);
    }

    @Operation(summary = "Масив усіх карток")
    @GetMapping("/cards")
    public ResponseEntity<List<Card>> getAllCards() {
        List<Card> cards = cardService.fetchCardsList();
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Інформація по картці за первинним ключем")
    @GetMapping("/cards/{card-id}")
    public ResponseEntity<Card> getCardById(@PathVariable("card-id") Integer cardId) {
        return ResponseEntity.ok(cardService.fetchCardById(cardId));
    }

    @Operation(summary = "Пошук карток за шаблоном номеру телефону")
    @GetMapping("/cards/search/fuzzy/{phone-number-pattern}")
    public ResponseEntity<List<Card>> getCardsByPhoneNumberPattern(@PathVariable("phone-number-pattern") String phoneNumberPattern) {
        List<Card> cards = cardService.fetchCardByPhoneNumberPattern(phoneNumberPattern);
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Пошук картки за повним номером телефону")
    @GetMapping("/cards/search/exact/{phone-number-exact}")
    public ResponseEntity<Card> getCardByPhoneNumber(@PathVariable("phone-number-exact") String phoneNumberExact) {
        return ResponseEntity.ok(cardService.fetchCardByPhoneNumber(phoneNumberExact));
    }

    @Operation(summary = "Пошук картки за повним номером картки")
    @GetMapping("/cards/search/{card-number}")
    public ResponseEntity<Card> getCardByCardNumber(@PathVariable("card-number") String cardNumber) {
        return ResponseEntity.ok(cardService.fetchCardByCardNumber(cardNumber));
    }

    @Operation(summary = "Масив усіх карток доступних до видачі на філії")
    @GetMapping("/cards/available")
    public ResponseEntity<List<Card>> getUnreleasedCards() {
        List<Card> cards = cardService.fetchUnreleasedCards();
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Масив усіх карток доступних до видачі на філії по ідентифікатору оператора")
    @GetMapping("/cards/available/{operator-id}")
    public ResponseEntity<List<Card>> getUnreleasedCardsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        List<Card> cards = cardService.fetchUnreleasedCardsByOperator(operatorId);
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Блокування картки")
    @PostMapping("/cards/block")
    public ResponseEntity<CardBlockDTO> blockCard(@RequestBody CardBlockDTO cardBlock) {
        return ResponseEntity.ok(cardService.blockCard(cardBlock));
    }

    @Operation(summary = "Масив усіх наявних карток по ідентифікатору оператора")
    @GetMapping("/cards/operators/{operator-id}")
    public ResponseEntity<List<Card>> getAllCardsByOperatorId(@PathVariable("operator-id") Integer operatorId) {
        List<Card> cards = cardService.fetchAllCardsByOperator(operatorId);
        if (cards.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(cards);
    }

    @Operation(summary = "Розблокування картки")
    @PostMapping("/cards/unblock")
    public ResponseEntity<CardBlockDTO> unblockCard(@RequestBody CardBlockDTO unblock) {
        return ResponseEntity.ok(cardService.unblockCard(unblock));
    }

    @Operation(summary = "Інформація про блокування картки")
    @GetMapping("/cards/{card-id}/block-info")
    public ResponseEntity<CardBlockDTO> getBlockInfoByCardId(@PathVariable("card-id") Integer cardId) {
        CardBlockDTO cardBlock = cardService.fetchBlockInfoByCard(cardId);
        return ResponseEntity.ok(cardBlock);
    }

    @Operation(summary = "Резервування картки")
    @PatchMapping("/cards/{card-id}/reservation")
    public ResponseEntity<MessageResponseDTO> reservationCard(@PathVariable("card-id") Integer cardId) {
        return ResponseEntity.ok(cardService.reservationCard(cardId));
    }

    @Operation(summary = "Імпорт карток з Excel файла")
    @PatchMapping(value = "/cards/import/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportSummaryResponseDTO> importCards(@RequestParam("file")MultipartFile file) {
        return ResponseEntity.ok(cardService.importCardsFromFile(file));
    }

    @Operation(summary = "Видалення картки за первиним ключем")
    @DeleteMapping("/cards/{card-id}")
    public ResponseEntity<Void> deleteCard(@PathVariable("card-id") Integer cardId) {
        cardService.deleteCardById(cardId);
        return ResponseEntity.noContent().build();
    }
}

