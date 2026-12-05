
package com.slotwise.integration;

import com.slotwise.entity.Appointment;
import com.slotwise.entity.AppointmentStatus;
import com.slotwise.entity.Provider;
import com.slotwise.repository.AppointmentRepository;
import com.slotwise.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AppointmentConcurrencyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @BeforeEach
    void setUp() {
        appointmentRepository.deleteAll();
        providerRepository.deleteAll();
    }

    @Test
    void shouldAllowOnlyOneBookingWhenOneHundredRequestsCompeteForSameSlot()
            throws Exception {

        Provider provider = providerRepository.saveAndFlush(
                new Provider("Dr. Concurrency", "General Physician")
        );

        LocalDateTime start = LocalDateTime.now().plusDays(5).withNano(0);
        LocalDateTime end = start.plusHours(1);

        String request = """
                {
                    "customerName": "Rahul",
                    "providerId": %d,
                    "serviceName": "General Checkup",
                    "startTime": "%s",
                    "endTime": "%s"
                }
                """.formatted(provider.getId(), start, end);

        int requestCount = 500;

        ExecutorService executor = Executors.newFixedThreadPool(requestCount);
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch startSignal = new CountDownLatch(1);

        List<Future<Integer>> results = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    startSignal.await();

                    return mockMvc.perform(
                                    post("/api/appointments")
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(request)
                            )
                            .andReturn()
                            .getResponse()
                            .getStatus();
                }));
            }

            assertTrue(ready.await(30, TimeUnit.SECONDS));
            startSignal.countDown();

            int successCount = 0;
            int rejectedCount = 0;

            for (Future<Integer> result : results) {
                int status = result.get(60, TimeUnit.SECONDS);

                if (status == 201) {
                    successCount++;
                } else if (status == 400) {
                    rejectedCount++;
                }
            }

            assertEquals(1, successCount);
            assertEquals(499, rejectedCount);
            assertEquals(1, appointmentRepository.count());

            List<Appointment> appointments = appointmentRepository.findAll();

            assertEquals(
                    1,
                    appointments.stream()
                            .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                            .count()
            );

        } finally {
            startSignal.countDown();
            executor.shutdownNow();
        }
    }
}
