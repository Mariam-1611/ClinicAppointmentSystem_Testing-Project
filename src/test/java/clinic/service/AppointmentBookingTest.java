package clinic.service;

import clinic.model.Appointment;
import clinic.model.AppointmentStatus;
import clinic.repository.AppointmentRepository;
import clinic.repository.DoctorRepository;
import clinic.repository.InMemoryAppointmentRepository;
import clinic.repository.InMemoryDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentBookingTest {

    private static final ZoneId ZONE = ZoneId.of("Africa/Cairo");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 17, 10, 0);

    private AppointmentRepository appointments;
    private DoctorRepository doctors;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        appointments = new InMemoryAppointmentRepository();
        doctors = new InMemoryDoctorRepository();
        Clock fixedClock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
        service = new AppointmentService(appointments, doctors, fixedClock);
    }

    @Test
    void booksValidAppointment() {
        LocalDateTime appointmentTime = NOW.plusDays(1);

        Appointment result = service.bookAppointment(10, 1, appointmentTime);

        assertEquals(1, result.getId());
        assertEquals(10, result.getPatientId());
        assertEquals(1, result.getDoctorId());
        assertEquals(appointmentTime, result.getDateTime());
        assertEquals(AppointmentStatus.BOOKED, result.getStatus());
        assertSame(result, appointments.findById(result.getId()));
    }

    @Test
    void rejectsInvalidPatientDoctorOrMissingDate() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.bookAppointment(0, 1, NOW.plusDays(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.bookAppointment(10, 0, NOW.plusDays(1))),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.bookAppointment(10, 1, null))
        );
        assertTrue(appointments.findAll().isEmpty());
    }

    @Test
    void rejectsUnknownDoctor() {
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 99, NOW.plusDays(1)));
        assertTrue(appointments.findAll().isEmpty());
    }

    @Test
    void rejectsUnavailableDoctor() {
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 4, NOW.plusDays(1)));
        assertTrue(appointments.findAll().isEmpty());
    }

    @Test
    void rejectsAppointmentAtOrBeforeCurrentTime() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.bookAppointment(10, 1, NOW)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> service.bookAppointment(10, 1, NOW.minusMinutes(1)))
        );
    }

    @Test
    void allowsThirdActiveAppointmentButRejectsFourth() {
        service.bookAppointment(10, 1, NOW.plusDays(1));
        service.bookAppointment(10, 2, NOW.plusDays(2));

        assertDoesNotThrow(() -> service.bookAppointment(10, 3, NOW.plusDays(3)));
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 1, NOW.plusDays(4)));
        assertEquals(3, appointments.findAll().size());
    }

    @Test
    void rejectsDoctorOrPatientTimeConflict() {
        LocalDateTime time = NOW.plusDays(1);
        service.bookAppointment(10, 1, time);

        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(11, 1, time),
                "Doctor cannot have two active appointments at the same time");
        assertThrows(IllegalArgumentException.class,
                () -> service.bookAppointment(10, 2, time),
                "Patient cannot have two active appointments at the same time");
        assertEquals(1, appointments.findAll().size());
    }

    @Test
    void returnsOnlyAppointmentsForRequestedPatient() {
        service.bookAppointment(10, 1, NOW.plusDays(1));
        service.bookAppointment(11, 2, NOW.plusDays(2));
        service.bookAppointment(10, 3, NOW.plusDays(3));

        List<Appointment> result = service.getPatientAppointments(10);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getPatientId() == 10));
    }

    @Test
    void returnsEmptyListWhenPatientHasNoAppointments() {
        assertTrue(service.getPatientAppointments(10).isEmpty());
    }

    @Test
    void rejectsInvalidPatientIdWhenViewingAppointments() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getPatientAppointments(0));
    }
}
