package ua.pl.poe.sim.service.reporting;


import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ua.pl.poe.sim.dto.BatchCardsEmissionResponseDTO;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.entity.dictionary.Operator;
import ua.pl.poe.sim.service.OperatorService;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmissionIDocReport {

    final OperatorService operatorService;

    List<CardEmission> cardsEmission;
    List<String> headerValues = List.of("ICC", "MSISDN", "IP", "APN");
    InetAddress stubForNullAddress = InetAddress.getLoopbackAddress();
    Map<Operator, Long> countByOperator;
    @Value("${jboss.server.data.dir}")
    private String jbossServerDataDir;


    public EmissionIDocReport(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    public BatchCardsEmissionResponseDTO generateEmissionIDocReport(List<CardEmission> cardsEmission) {
        this.cardsEmission = cardsEmission;
        countByOperator = countByOperator();
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        List<Operator> operators = operatorService.fetchAllOperators();
        String reportName = generateFileName();
        String fileOutputPath = jbossServerDataDir + "/download/" + reportName;

        try (Workbook workbook = new XSSFWorkbook()) {
            operators.forEach(operator -> createReportSheet(workbook, operator));
            try (OutputStream os = new FileOutputStream(fileOutputPath)) {
                workbook.write(os);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        BatchCardsEmissionResponseDTO batchCardsEmissionDTO = new BatchCardsEmissionResponseDTO();
        batchCardsEmissionDTO.setMessage(getResponseMessage());
        batchCardsEmissionDTO.setReportURL(baseUrl + "/report/" + reportName);
        return batchCardsEmissionDTO;
    }

    private List<Card> filterCardsByOperator(Integer operatorId) {
        return cardsEmission.stream().map(CardEmission::getCard).filter(card -> {
            return Objects.equals(card.getOperator().getId(), operatorId);
        }).toList();
    }

    private void createReportSheet(Workbook workbook, Operator operator) {
        List<Card> cards = filterCardsByOperator(operator.getId());
        if (!cards.isEmpty()) {
            Sheet sheet = workbook.createSheet(operator.getOperatorName());
            Row header = sheet.createRow(0);
            for (int i = 0; i < headerValues.size(); i++) {
                header.createCell(i).setCellValue(headerValues.get(i));
            }
            for (int i = 0; i < cards.size(); i++) {
                Row row = sheet.createRow(i + 1); // header has 0 position
                row.createCell(0).setCellValue(cards.get(i).getCardNumber());
                row.createCell(1).setCellValue(cards.get(i).getPhoneNumber());
                row.createCell(2).setCellValue(Optional.ofNullable(cards.get(i).getIpAddress()).orElse(stubForNullAddress).getHostAddress());
                row.createCell(3).setCellValue(Optional.ofNullable(cards.get(i).getApnName()).orElse("n/a"));
            }
        }
    }

    private String generateFileName() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-dd-MM"));
        String idocNumber = cardsEmission.get(0).getIdocNumber();
        Set<Operator> operators = countByOperator.keySet();
        StringBuilder sb = new StringBuilder(today);
        sb.append("_Хоменко_");
        for (Operator operator : operators) {
            Long count = countByOperator.get(operator);
            if (count > 0) {
                sb.append(count);
                sb.append(operator.getOperatorName());
                sb.append("_");
            }
        }
        sb.append(idocNumber);
        return sb + ".xlsx";
    }

    private Map<Operator, Long> countByOperator() {
        List<Card> cards = cardsEmission.stream().map(CardEmission::getCard).toList();
        return cards.stream().collect(Collectors.groupingBy(Card::getOperator, Collectors.counting()));
    }

    private String getResponseMessage() {
        StringBuilder sb = new StringBuilder("Передано карток: ");
        Set<Operator> operators = countByOperator.keySet();
        for (Operator operator : operators) {
            Long count = countByOperator.get(operator);
            if (count > 0) {
                sb.append(operator.getOperatorName());
                sb.append(": ");
                sb.append(count);
                sb.append(", ");
            }
        }
        sb.append("загалом: ");
        sb.append(cardsEmission.size());
        return sb.toString();
    }

}
