package com.erp.graphql;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureGraphQlTester
@ActiveProfiles("test")
class GraphQlApiTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockBean
    private StringRedisTemplate redisTemplate;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void queriesChartOfAccountsAndFinancialDashboardOverGraphQl() {
        graphQlTester.document("""
                query {
                  health
                  chartOfAccounts(level: 1) {
                    code
                    name
                    level
                    type
                  }
                  allProjectsFinancialDashboard {
                    projectId
                    projectName
                    contractValueLyd
                  }
                }
                """)
                .execute()
                .path("health").entity(String.class).isEqualTo("OK")
                .path("chartOfAccounts").entityList(Object.class).hasSize(5)
                .path("allProjectsFinancialDashboard[0].projectName").entity(String.class)
                .isEqualTo("مشروع برج طرابلس الإداري");
    }
}
