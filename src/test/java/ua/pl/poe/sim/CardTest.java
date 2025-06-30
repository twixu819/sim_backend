package ua.pl.poe.sim;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import ua.pl.poe.sim.dto.BatchCardsEmissionResponseDTO;
import ua.pl.poe.sim.dto.CardBlockDTO;
import ua.pl.poe.sim.dto.CardDTO;
import ua.pl.poe.sim.dto.mappers.CardBlockMapper;
import ua.pl.poe.sim.dto.mappers.CardEmissionMapper;
import ua.pl.poe.sim.dto.mappers.CardMapper;
import ua.pl.poe.sim.dto.mappers.TariffMapper;
import ua.pl.poe.sim.entity.Card;
import ua.pl.poe.sim.entity.CardBlock;
import ua.pl.poe.sim.entity.CardEmission;
import ua.pl.poe.sim.service.*;
import ua.pl.poe.sim.service.reporting.EmissionIDocReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class CardTest {

    @Autowired
    ObjectMapper objectMapper;
    Card card;
    List<Card> cardList;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CardService cardService;
    @Autowired
    private FilialService filialService;
    @Autowired
    private CostsGroupService costsGroupService;
    @Autowired
    private EmissionIDocReport emissionIDocReport;
    @Autowired
    private CardMapper cardMapper;
    @Autowired
    private CardStatusService statusService;
    @Autowired
    private OperatorService operatorService;
    @Autowired
    private TariffService tariffService;
    @Autowired
    private CardBlockMapper cardBlockMapper;
    @Autowired
    private CardEmissionMapper cardEmissionMapper;
    @Autowired
    private TariffMapper tariffMapper;

    @BeforeEach
    void init() throws Exception {
        ResultActions perform = mockMvc.perform(MockMvcRequestBuilders.get("/cards/1"));
        MockHttpServletResponse response = perform.andReturn().getResponse();
        card = objectMapper.readValue(response.getContentAsString(), Card.class);
        perform = mockMvc.perform(MockMvcRequestBuilders.get("/cards"));
        response = perform.andReturn().getResponse();
        cardList = objectMapper.readValue(response.getContentAsString(), new TypeReference<List<Card>>() {
        });

    }

    @Test
    public void testBlockCard() throws Exception {
        CardBlockDTO block = new CardBlockDTO();
        block.setCardId(59);
        block.setBlockDate(LocalDate.now());
        block.setUnblockDate(LocalDate.now().plusYears(1));
        block.setBlockReason("Block reason");
        cardService.blockCard(block);
    }

    @Test
    public void testUnblockCard() throws Exception {
        CardBlockDTO block = new CardBlockDTO();
        block.setCardId(59);
        block.setBlockDate(LocalDate.now());
        block.setUnblockDate(LocalDate.now().plusYears(1));
        block.setBlockReason("Unblock reason");
        cardService.blockCard(block);
    }

    @Test
    public void testBatchEmission() throws Exception {
        List<CardEmission> cards = new ArrayList<>();
        cardList.forEach(card1 -> {
            CardEmission emission = new CardEmission();
            emission.setCard(card1);
            emission.setCardHolder("User");
            emission.setFilial(filialService.fetchFilialById(108).orElse(null));
            emission.setCostsGroup(costsGroupService.fetchCostsGroup(1).orElse(null));
            emission.setIdocNumber("23-22134");
            emission.setReleaseDate(LocalDate.now());
            emission.setReturnDate(LocalDate.now().plusYears(1));
            cards.add(emission);
        });
        //cardService.batchCardsEmission(cards);
        BatchCardsEmissionResponseDTO batchCardsEmissionResponseDTO = emissionIDocReport.generateEmissionIDocReport(cardEmissionMapper.toCardEmissionDTO(cards));
    }

    @Test
    public void testIDocGeneration() throws Exception {
        CardEmission emission = new CardEmission();
        emission.setCard(card);
        emission.setCardHolder("User");
        emission.setFilial(filialService.fetchFilialById(108).orElse(null));
        emission.setCostsGroup(costsGroupService.fetchCostsGroup(1).orElse(null));
        emission.setIdocNumber("23-22134");
        emission.setReleaseDate(LocalDate.now());
        emission.setReturnDate(LocalDate.now().plusYears(1));
        List<CardEmission> cards = List.of(emission);
        BatchCardsEmissionResponseDTO batchCardsEmissionResponseDTO = emissionIDocReport.generateEmissionIDocReport(cardEmissionMapper.toCardEmissionDTO(cards));
    }

    @Test
    public void testCardEntityToDtoMapping() throws Exception {
        CardDTO cardDTO = cardMapper.toCardDTO(card);
        System.out.println(cardDTO.toString());
        Card mappedCard = cardMapper.toCard(cardDTO);
        mappedCard.setId(cardDTO.getCardId());
        mappedCard.setStatus(statusService.fetchCardStatusById(cardDTO.getCardStatusId()));
        mappedCard.setOperator(operatorService.fetchOperatorById(cardDTO.getOperatorId()));
        mappedCard.setTariff(tariffMapper.toTariff(tariffService.fetchTariffById(cardDTO.getTariffId())));
        System.out.println(mappedCard);
    }

    @Test
    public void testCardBlockMapping() throws Exception {
        CardBlockDTO cardBlockDTO = new CardBlockDTO();
        cardBlockDTO.setCardId(59);
        cardBlockDTO.setBlockDate(LocalDate.now());
        cardBlockDTO.setBlockReason("Block reason");
        cardBlockDTO.setBlockedBy("User");
        CardBlock cardBlock = new CardBlock();
        cardBlockMapper.toCardBlock(cardBlock, cardBlockDTO, cardService);
        System.out.println(cardBlock.toString());
    }
}
