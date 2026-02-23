package org.infinispan;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.infinispan.api.annotations.indexing.Basic;
import org.infinispan.api.annotations.indexing.Indexed;
import org.infinispan.protostream.annotations.Proto;

@Proto
@Indexed
public record CacheValue(
      long dataDiCaricamento,

      @Basic(sortable = true, aggregable = true)
      long idProgressivo,

      @Basic(sortable = true, aggregable = true)
      String nomeFile,

      @Basic(sortable = true, aggregable = true)
      String Reporting_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Other_counterparty,

      @Basic(sortable = true, aggregable = true)
      String counterPartySide,

      @Basic(sortable = true, aggregable = true)
      String triPartyAgent,

      @Basic(sortable = true, aggregable = true)
      String agentLender,

      @Basic(sortable = true, aggregable = true, name = "Count_of_UTI")
      long Count_of_UTI,

      @Basic(sortable = true, aggregable = true, name = "Type_of_SFT")
      String Type_of_SFT,

      @Basic(sortable = true, aggregable = true)
      String cleared,

      @Basic(sortable = true, aggregable = true)
      String tradingVenue,

      String masterAgreementType,
      long maturityDate,
      String generalCollateralIndicator,
      String openTerm,
      String ratesFixed,
      String ratesFloating,
      String ratesBsbCalculated,
      String lendingFee,
      double principalAmountOnValueDate,
      String principalAmountCurrency,
      String priceCurrency1,
      String securityQuality,
      String securityType,
      String marketValue,
      String outstandingMarginLoan,
      String baseCurrencyOfOutstandingMarginLoan,
      String shortMarketValue,
      String collateralisationOfNetExposure,

      @Basic(sortable = true, aggregable = true)
      String typeOfCollateralComponent,

      double cashCollateralAmount,
      String cashCollateralCurrency,
      double collateralQuantityOrNominalAmount,
      String priceCurrency2,
      String collateraMarketValue,
      String haircutOrMargin,

      @Basic(sortable = true, aggregable = true)
      String collateralQuality,

      long maturityDateOfTheSecurity,
      String jurisdictionOfTheIssuer,

      @Basic(sortable = true, aggregable = true)
      String collateralType,

      String trToWhichTheOtherCounterpartyReported,

      @Basic(sortable = true, aggregable = true)
      String reconciliationStatus,

      String initialMarginPosted,
      String variationMarginPosted,
      String excessCollateralPosted,
      String valueOfReusedCollateral,
      String estimatedReuseOfCollateral,
      String reinvestmentRate,
      String typeOfReinvestedCashInvestment,
      String reinvestedCashAmount,
      String businessMessageIdentifier,
      String messageDefinitionIdentifier,
      String businessService,
      long creationDate,
      String technicalRecordIdentification,
      long dataDiRicezione,
      String tradeRepository,
      String flusso,

      @Basic(sortable = true, aggregable = true, name = "Received_Report_Date")
      long Received_Report_Date,

      @Basic(sortable = true, aggregable = true)
      String actionType
) {

      public static CacheValue create(long receivedDate) {
            ThreadLocalRandom random = ThreadLocalRandom.current();

            // 2. Realistic SFTR Constants
            String[] sftTypes = {"MGLD", "REPO", "SLEB", "BSBK"}; // Real regulatory types
            String[] sides = {"TAKE", "GIVE", "COLL", "DAIR"};
            String[] collateralTypes = {"OEQU", "GOVT", "BOND", "CASH"};
            String currentSftType = sftTypes[random.nextInt(sftTypes.length)];

            // Helper to generate fake LEI codes (20 chars)
            String rptCpty = "LEI" + UUID.randomUUID().toString().replace("-", "").substring(0, 17).toUpperCase();
            String otherCpty = "LEI" + UUID.randomUUID().toString().replace("-", "").substring(0, 17).toUpperCase();

            // 3. Construct the sparse entity
            return new CacheValue(
                  System.currentTimeMillis(),                           // dataDiCaricamento
                  Math.abs(random.nextLong()),                          // idProgressivo
                  "TRRGS_" + currentSftType + "_R00" + random.nextInt(1000) + ".xml", // nomeFile

                  rptCpty,                                              // Reporting_counterparty
                  otherCpty,                                            // Other_counterparty
                  sides[random.nextInt(sides.length)],                  // counterPartySide

                  null,                                                 // triPartyAgent (Unused)
                  null,                                                 // agentLender (Unused)

                  1,                                                    // countOfUti (Usually 1)

                  currentSftType,                                       // typeOfSft

                  null,                                                 // cleared
                  null,                                                 // tradingVenue
                  null,                                                 // masterAgreementType

                  0L,                                                   // maturityDate (Primitive unused = 0)
                  null,                                                 // generalCollateralIndicator
                  null,                                                 // openTerm
                  null,                                                 // ratesFixed
                  null,                                                 // ratesFloating
                  null,                                                 // ratesBsbCalculated
                  null,                                                 // lendingFee
                  0.0,                                                  // principalAmountOnValueDate (Primitive unused = 0.0)
                  null,                                                 // principalAmountCurrency
                  null,                                                 // priceCurrency1
                  null,                                                 // securityQuality
                  null,                                                 // securityType
                  null,                                                 // marketValue

                  String.format("%.2f", random.nextDouble() * 1_000_000), // outstandingMarginLoan (Present in JSON)

                  null,                                                 // baseCurrencyOfOutstandingMarginLoan
                  null,                                                 // shortMarketValue
                  null,                                                 // collateralisationOfNetExposure
                  null,                                                 // typeOfCollateralComponent
                  0.0,                                                  // cashCollateralAmount
                  null,                                                 // cashCollateralCurrency
                  0.0,                                                  // collateralQuantityOrNominalAmount
                  null,                                                 // priceCurrency2
                  null,                                                 // collateraMarketValue
                  null,                                                 // haircutOrMargin
                  null,                                                 // collateralQuality
                  0L,                                                   // maturityDateOfTheSecurity
                  null,                                                 // jurisdictionOfTheIssuer

                  collateralTypes[random.nextInt(collateralTypes.length)], // collateralType (Present in JSON)

                  "TRRGS",                                              // trToWhichTheOtherCounterpartyReported
                  null,                                                 // reconciliationStatus
                  null,                                                 // initialMarginPosted
                  null,                                                 // variationMarginPosted
                  null,                                                 // excessCollateralPosted
                  null,                                                 // valueOfReusedCollateral
                  null,                                                 // estimatedReuseOfCollateral
                  null,                                                 // reinvestmentRate
                  null,                                                 // typeOfReinvestedCashInvestment
                  null,                                                 // reinvestedCashAmount

                  UUID.randomUUID().toString().substring(0, 15),        // businessMessageIdentifier
                  "auth.105.001.01",                                    // messageDefinitionIdentifier
                  "SFTR_PROD",                                          // businessService
                  System.currentTimeMillis() - 3600000,                 // creationDate
                  UUID.randomUUID().toString(),                         // technicalRecordIdentification
                  System.currentTimeMillis(),                           // dataDiRicezione
                  "TRRGS",                                              // tradeRepository
                  "SFTPOS",                                             // flusso

                  receivedDate,                               // receivedReportDate (HIT/MISS TARGET)

                  "Overview"                                            // actionType
            );
      }
}
