package org.infinispan;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.infinispan.api.annotations.indexing.Basic;
import org.infinispan.api.annotations.indexing.Indexed;
import org.infinispan.protostream.annotations.Proto;

@Proto
@Indexed
public record SFTTRS(
      long data_di_caricamento,

      @Basic(sortable = true, aggregable = true)
      long id_progressivo,

      @Basic(sortable = true, aggregable = true)
      String nome_file,

      String Business_Message_Identifier,
      String Message_Definition_Identifier,
      String Business_Service,
      long Creation_Date,
      String Technical_Record_Identification,

      @Basic(sortable = true, aggregable = true)
      long Reporting_timestamp,

      @Basic(sortable = true, aggregable = true)
      String Report_submitting_entity,

      @Basic(sortable = true, aggregable = true)
      String Reporting_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Nature_of_the_reporting_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Sector_of_the_reporting_counterparty,

      String Additional_sector_classification,

      @Basic(sortable = true, aggregable = true)
      String Branch_of_the_reporting_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Branch_of_the_other_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Counterparty_side,

      @Basic(sortable = true, aggregable = true)
      String Entity_responsible_for_the_report,

      @Basic(sortable = true, aggregable = true)
      String Other_counterparty,

      @Basic(sortable = true, aggregable = true)
      String Country_of_the_other_Counterparty,

      @Basic(sortable = true, aggregable = true)
      String Beneficiary,

      @Basic(sortable = true, aggregable = true)
      String Triparty_agent,

      @Basic(sortable = true, aggregable = true)
      String Broker,

      @Basic(sortable = true, aggregable = true)
      String Clearing_member,

      @Basic(sortable = true, aggregable = true)
      String Central_Securities_Depository_CSD_participant_or_indirect_participant,

      @Basic(sortable = true, aggregable = true)
      String Agent_lender,

      @Basic(sortable = true, aggregable = true)
      String Unique_Transaction_Identifier_UTI,

      String Report_tracking_number,

      @Basic(sortable = true, aggregable = true)
      long Event_date,

      @Basic(sortable = true, aggregable = true)
      String Type_of_SFT,

      @Basic(sortable = true, aggregable = true)
      String Cleared,

      long Clearing_timestamp,

      @Basic(sortable = true, aggregable = true)
      String CCP,

      @Basic(sortable = true, aggregable = true)
      String Trading_venue,

      String Master_agreement_type,
      String Other_master_agreement_type,
      String Master_agreement_version,
      long Execution_timestamp,
      long Value_date_Start_date,
      long Maturity_date_End_date,
      long Termination_date,
      String Minimum_notice_period,
      long Earliest_callback_date,
      String General_collateral_Indicator,
      String Delivery_By_Value_indicator,
      String Method_used_to_provide_collateral,

      @Basic(sortable = true, aggregable = true)
      String Open_term,

      String Termination_optionality,
      String Fixed_rate,
      String Day_count_convention,
      String Floating_rate,
      String Floating_rate_reference_period_time_period,
      String Floating_rate_reference_period_multiplier,
      String Floating_rate_payment_frequency_time_period,
      String Floating_rate_payment_frequency_multiplier,
      String Floating_rate_reset_frequency_time_period,
      String Floating_rate_reset_frequency_multiplier,
      String Spread,
      double Margin_lending_currency_amount,
      String Margin_lending_currency,
      String Adjusted_rate,
      String Rate_date,
      String Principal_amount_on_the_value_date,
      String Principal_amount_on_the_maturity_date,
      String Principal_amount_currency,

      @Basic(sortable = true, aggregable = true)
      String Type_of_asset,

      @Basic(sortable = true, aggregable = true)
      String Security_identifier,

      @Basic(sortable = true, aggregable = true)
      String Classification_of_a_security,

      String Base_product_1,
      String Sub_product_1,
      String Further_sub_product_1,
      String Quantity_or_nominal_amount,
      String Unit_of_measure,
      String Currency_of_nominal_amount,
      String Security_or_commodity_price,
      String Price_currency_1,

      @Basic(sortable = true, aggregable = true)
      String Security_quality,

      String Maturity_of_the_security,

      @Basic(sortable = true, aggregable = true)
      String Jurisdiction_of_the_issuer_1,

      @Basic(sortable = true, aggregable = true)
      String LEI_of_the_issuer_1,

      @Basic(sortable = true, aggregable = true)
      String Security_type,

      @Basic(sortable = true, aggregable = true)
      String Loan_value,

      String Market_value,
      String Fixed_rebate_rate,
      String Floating_rebate_rate,
      String Floating_rebate_rate_reference_period_time_period,
      String Floating_rebate_rate_reference_period_multiplier,
      String Floating_rebate_rate_payment_frequency_time_period,
      String Floating_rebate_rate_payment_frequency_multiplier,
      String Floating_rebate_rate_reset_frequency_time_period,
      String Floating_rebate_rate_reset_frequency_multiplier,
      String Spread_of_the_rebate_rate,

      @Basic(sortable = true, aggregable = true)
      String Lending_fee,

      String Exclusive_arrangements,
      String Outstanding_margin_loan,
      String Base_currency_of_outstanding_margin_loan,
      String Short_market_value,

      @Basic(sortable = true, aggregable = true)
      String Uncollateralised_Securities_Lending_flag,

      @Basic(sortable = true, aggregable = true)
      String Collateralisation_of_net_exposure,

      long Value_date_of_the_collateral,

      @Basic(sortable = true, aggregable = true)
      String Type_of_collateral_component,

      String Cash_collateral_amount,
      String Cash_collateral_currency,

      @Basic(sortable = true, aggregable = true)
      String Identification_of_a_security_used_as_collateral,

      @Basic(sortable = true, aggregable = true)
      String Classification_of_a_security_used_as_collateral,

      String Base_product_2,
      String Sub_product_2,
      String Further_sub_product_2,
      String Collateral_quantity_or_nominal_amount,
      String Collateral_unit_of_measure,
      String Currency_of_collateral_nominal_amount,
      String Price_currency_2,
      String Price_per_unit,
      String Collateral_market_value,
      String Haircut_or_margin,

      @Basic(sortable = true, aggregable = true)
      String Collateral_quality,

      String Maturity_date_of_the_security,

      @Basic(sortable = true, aggregable = true)
      String Jurisdiction_of_the_issuer_2,

      @Basic(sortable = true, aggregable = true)
      String LEI_of_the_issuer_2,

      @Basic(sortable = true, aggregable = true)
      String Collateral_type,

      @Basic(sortable = true, aggregable = true)
      String Availability_for_collateral_reuse,

      @Basic(sortable = true, aggregable = true)
      String Collateral_basket_identifier,

      String Portfolio_code,

      @Basic(sortable = true, aggregable = true)
      String Action_type,

      @Basic(sortable = true, aggregable = true)
      String Level,

      @Basic(sortable = true, aggregable = true)
      String reconciliation_flag,

      long Data_di_ricezione,
      String Trade_repository,
      String Flusso,

      @Basic(sortable = true, aggregable = true)
      long Received_Report_Date
) {
   // 1. Generators
   private static final String[] sftTypes = {"REPO", "SLEB", "BSBK", "MGLD"};
   private static final String[] actions = {"NEWT", "MODI", "ETRM", "VALU", "CORR"};
   private static final String[] sides = {"GIVE", "TAKE", "COLL"};
   private static final String[] countries = {"GB", "US", "DE", "FR", "IT", "JP"};
   private static final String[] currencies = {"EUR", "USD", "GBP", "JPY"};
   private static final String[] boolFlags = {"true", "false"};
   private static final String[] quality = {"INVG", "NIVG", "NOTR"}; // Investment Grade, Non-Investment, No Rating

   public static SFTTRS create(long receivedDate) {
      ThreadLocalRandom random = ThreadLocalRandom.current();

      String currentSft = sftTypes[random.nextInt(sftTypes.length)];
      String currentAction = actions[random.nextInt(actions.length)];
      String rptCpty = "LEI" + UUID.randomUUID().toString().replace("-", "").substring(0, 17).toUpperCase();
      String otherCpty = "LEI-" + random.nextInt(198);

      // 2. Construct
      return new SFTTRS(
            System.currentTimeMillis(),                           // data_di_caricamento
            Math.abs(random.nextLong()),                          // id_progressivo
            "SFTTRS_" + currentSft + "_R" + random.nextInt(999) + ".xml", // nome_file

            UUID.randomUUID().toString(),                         // Business_Message_Identifier
            "auth.052.001.01",                                    // Message_Definition_Identifier
            "SFTTRS_PROD",                                        // Business_Service
            System.currentTimeMillis() - 3600000,                 // Creation_Date
            UUID.randomUUID().toString(),                         // Technical_Record_Identification
            System.currentTimeMillis(),                           // Reporting_timestamp

            rptCpty,                                              // Report_submitting_entity
            rptCpty,                                              // Reporting_counterparty
            "L",                                                  // Nature_of_the_reporting_counterparty (L=Financial)
            "INUN",                                               // Sector_of_the_reporting_counterparty (Insurance)
            null,                                                 // Additional_sector_classification
            countries[random.nextInt(countries.length)],          // Branch_of_the_reporting_counterparty
            countries[random.nextInt(countries.length)],          // Branch_of_the_other_counterparty
            sides[random.nextInt(sides.length)],                  // Counterparty_side

            rptCpty,                                              // Entity_responsible_for_the_report
            otherCpty,                                            // Other_counterparty
            countries[random.nextInt(countries.length)],          // Country_of_the_other_Counterparty

            null,                                                 // Beneficiary
            null,                                                 // Triparty_agent
            null,                                                 // Broker
            null,                                                 // Clearing_member
            null,                                                 // Central_Securities_Depository_CSD_participant_or_indirect_participant
            null,                                                 // Agent_lender

            "UTI-" + random.nextInt(50_000), // Unique_Transaction_Identifier_UTI
            null,                                                 // Report_tracking_number

            System.currentTimeMillis(),                           // Event_date
            currentSft,                                           // Type_of_SFT

            boolFlags[random.nextInt(boolFlags.length)],          // Cleared
            0L,                                                   // Clearing_timestamp
            null,                                                 // CCP
            "XOFF",                                               // Trading_venue

            "GMRA",                                               // Master_agreement_type
            null,                                                 // Other_master_agreement_type
            "2011",                                               // Master_agreement_version
            System.currentTimeMillis(),                           // Execution_timestamp
            System.currentTimeMillis(),                           // Value_date_Start_date
            System.currentTimeMillis() + 86400000L,               // Maturity_date_End_date
            0L,                                                   // Termination_date
            null,                                                 // Minimum_notice_period
            0L,                                                   // Earliest_callback_date
            "GENE",                                               // General_collateral_Indicator
            "false",                                              // Delivery_By_Value_indicator
            "TTCA",                                               // Method_used_to_provide_collateral
            "false",                                              // Open_term

            null,                                                 // Termination_optionality
            null,                                                 // Fixed_rate
            "A004",                                               // Day_count_convention
            null,                                                 // Floating_rate
            null,                                                 // Floating_rate_reference_period_time_period
            null,                                                 // Floating_rate_reference_period_multiplier
            null,                                                 // Floating_rate_payment_frequency_time_period
            null,                                                 // Floating_rate_payment_frequency_multiplier
            null,                                                 // Floating_rate_reset_frequency_time_period
            null,                                                 // Floating_rate_reset_frequency_multiplier
            null,                                                 // Spread
            0.0,                                                  // Margin_lending_currency_amount
            null,                                                 // Margin_lending_currency
            null,                                                 // Adjusted_rate
            null,                                                 // Rate_date
            String.valueOf(random.nextInt(1000000)),              // Principal_amount_on_the_value_date
            String.valueOf(random.nextInt(1000000)),              // Principal_amount_on_the_maturity_date
            currencies[random.nextInt(currencies.length)],        // Principal_amount_currency

            "SECU",                                               // Type_of_asset
            "ISIN" + UUID.randomUUID().toString().substring(0,9), // Security_identifier
            "CFI" + random.nextInt(999),                          // Classification_of_a_security

            null,                                                 // Base_product_1
            null,                                                 // Sub_product_1
            null,                                                 // Further_sub_product_1
            String.valueOf(random.nextInt(500)),                  // Quantity_or_nominal_amount
            null,                                                 // Unit_of_measure
            currencies[random.nextInt(currencies.length)],        // Currency_of_nominal_amount
            String.valueOf(random.nextDouble() * 100),            // Security_or_commodity_price
            currencies[random.nextInt(currencies.length)],        // Price_currency_1

            quality[random.nextInt(quality.length)],              // Security_quality
            null,                                                 // Maturity_of_the_security
            countries[random.nextInt(countries.length)],          // Jurisdiction_of_the_issuer_1
            otherCpty,                                            // LEI_of_the_issuer_1
            "GOVT",                                               // Security_type
            String.valueOf(random.nextDouble() * 1000000),        // Loan_value

            String.valueOf(random.nextDouble() * 1000000),        // Market_value
            null,                                                 // Fixed_rebate_rate
            null,                                                 // Floating_rebate_rate
            null,                                                 // Floating_rebate_rate_reference_period_time_period
            null,                                                 // Floating_rebate_rate_reference_period_multiplier
            null,                                                 // Floating_rebate_rate_payment_frequency_time_period
            null,                                                 // Floating_rebate_rate_payment_frequency_multiplier
            null,                                                 // Floating_rebate_rate_reset_frequency_time_period
            null,                                                 // Floating_rebate_rate_reset_frequency_multiplier
            null,                                                 // Spread_of_the_rebate_rate
            "0.05",                                               // Lending_fee

            "false",                                              // Exclusive_arrangements
            null,                                                 // Outstanding_margin_loan
            null,                                                 // Base_currency_of_outstanding_margin_loan
            null,                                                 // Short_market_value

            "false",                                              // Uncollateralised_Securities_Lending_flag
            "true",                                               // Collateralisation_of_net_exposure
            System.currentTimeMillis(),                           // Value_date_of_the_collateral
            "SECU",                                               // Type_of_collateral_component

            null,                                                 // Cash_collateral_amount
            null,                                                 // Cash_collateral_currency
            "ISIN" + UUID.randomUUID().toString().substring(0,9), // Identification_of_a_security_used_as_collateral
            "CFI" + random.nextInt(999),                          // Classification_of_a_security_used_as_collateral

            null,                                                 // Base_product_2
            null,                                                 // Sub_product_2
            null,                                                 // Further_sub_product_2
            String.valueOf(random.nextInt(1000)),                 // Collateral_quantity_or_nominal_amount
            null,                                                 // Collateral_unit_of_measure
            currencies[random.nextInt(currencies.length)],        // Currency_of_collateral_nominal_amount
            currencies[random.nextInt(currencies.length)],        // Price_currency_2
            "100.00",                                             // Price_per_unit
            String.valueOf(random.nextDouble() * 100000),         // Collateral_market_value
            "0.02",                                               // Haircut_or_margin

            quality[random.nextInt(quality.length)],              // Collateral_quality
            null,                                                 // Maturity_date_of_the_security
            countries[random.nextInt(countries.length)],          // Jurisdiction_of_the_issuer_2
            otherCpty,                                            // LEI_of_the_issuer_2
            "GOVT",                                               // Collateral_type
            "true",                                               // Availability_for_collateral_reuse
            null,                                                 // Collateral_basket_identifier
            "PORTFOLIO_" + random.nextInt(100),                   // Portfolio_code

            currentAction,                                        // Action_type
            "TCTN",                                               // Level (Transaction)
            "1",                                                  // reconciliation_flag

            System.currentTimeMillis(),                           // Data_di_ricezione
            "TRRGS",                                              // Trade_repository
            "SFTPOS",                                             // Flusso
            receivedDate                                // Received_Report_Date
      );
   }
}
