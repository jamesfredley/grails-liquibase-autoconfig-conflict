package com.example

import grails.converters.JSON
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport
import org.springframework.context.ApplicationContext

class BugDemoController {

    @Autowired
    ApplicationContext applicationContext

    def index() {
        // Check if Spring Boot's LiquibaseAutoConfiguration was matched (i.e., active).
        // The ConditionEvaluationReport tracks which auto-configurations were evaluated
        // and whether their conditions matched.
        boolean liquibaseAutoConfigActive = false
        String detail = ''

        try {
            ConditionEvaluationReport report = ConditionEvaluationReport.get(applicationContext.beanFactory)

            // Check matched conditions - if LiquibaseAutoConfiguration is in the matched
            // set, Spring Boot created its own SpringLiquibase bean alongside the plugin's.
            def matched = report.conditionAndOutcomesBySource.keySet()
            liquibaseAutoConfigActive = matched.any { String key ->
                key.contains('LiquibaseAutoConfiguration')
            }

            if (liquibaseAutoConfigActive) {
                detail = 'LiquibaseAutoConfiguration is in the matched auto-configuration set'
            }

            // Also check unconditional classes (evaluated but no conditions)
            if (!liquibaseAutoConfigActive) {
                def unconditional = report.unconditionalClasses ?: []
                liquibaseAutoConfigActive = unconditional.any { String cls ->
                    cls.contains('LiquibaseAutoConfiguration')
                }
                if (liquibaseAutoConfigActive) {
                    detail = 'LiquibaseAutoConfiguration is in the unconditional class set'
                }
            }

            // Double check: see if it was excluded
            if (!liquibaseAutoConfigActive) {
                def exclusions = report.exclusions ?: []
                boolean excluded = exclusions.any { String cls ->
                    cls.contains('LiquibaseAutoConfiguration')
                }
                if (excluded) {
                    detail = 'LiquibaseAutoConfiguration was explicitly excluded'
                } else {
                    detail = 'LiquibaseAutoConfiguration was not found in matched, unconditional, or excluded sets'
                }
            }
        } catch (Exception e) {
            detail = "Could not read ConditionEvaluationReport: ${e.message}"
        }

        render([
            bug_present: liquibaseAutoConfigActive,
            detail     : detail,
            message    : liquibaseAutoConfigActive
                ? 'Spring Boot LiquibaseAutoConfiguration is active alongside the Grails Database Migration Plugin. ' +
                  'Both will attempt to run Liquibase migrations. Workaround: add spring.liquibase.enabled: false'
                : 'LiquibaseAutoConfiguration is not active. Only the Grails Database Migration Plugin manages Liquibase.'
        ] as JSON)
    }
}
