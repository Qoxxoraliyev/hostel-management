package com.hostel.hostel.management.config;

import com.hostel.hostel.management.entity.Authority;
import com.hostel.hostel.management.entity.User;
import com.hostel.hostel.management.enums.*;
import com.hostel.hostel.management.repository.AuthorityRepository;
import com.hostel.hostel.management.repository.HostelRepository;
import com.hostel.hostel.management.repository.UserRepository;
import com.hostel.hostel.management.security.AuthoritiesConstants;
import com.hostel.hostel.management.service.*;
import com.hostel.hostel.management.service.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Seeds demo accounts and a sample hostel so the API can be tried right away.
 * Enabled only with {@code app.demo.enabled=true} (env {@code APP_DEMO_ENABLED=true}).
 */
@Component
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DemoDataSeeder.class);

    public static final String DEMO_ADMIN_LOGIN = "admin@demo.com";
    public static final String DEMO_USER_LOGIN = "user@demo.com";
    public static final Set<String> DEMO_LOGINS = Set.of(DEMO_ADMIN_LOGIN, DEMO_USER_LOGIN);

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;
    private final HostelRepository hostelRepository;
    private final HostelService hostelService;
    private final FloorService floorService;
    private final RoomService roomService;
    private final StudentService studentService;
    private final FeeService feeService;
    private final PaymentService paymentService;
    private final FurnitureService furnitureService;
    private final MessService messService;
    private final MessEmployeeService messEmployeeService;
    private final VisitorService visitorService;

    public DemoDataSeeder(UserRepository userRepository,
                          AuthorityRepository authorityRepository,
                          PasswordEncoder passwordEncoder,
                          HostelRepository hostelRepository,
                          HostelService hostelService,
                          FloorService floorService,
                          RoomService roomService,
                          StudentService studentService,
                          FeeService feeService,
                          PaymentService paymentService,
                          FurnitureService furnitureService,
                          MessService messService,
                          MessEmployeeService messEmployeeService,
                          VisitorService visitorService) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
        this.hostelRepository = hostelRepository;
        this.hostelService = hostelService;
        this.floorService = floorService;
        this.roomService = roomService;
        this.studentService = studentService;
        this.feeService = feeService;
        this.paymentService = paymentService;
        this.furnitureService = furnitureService;
        this.messService = messService;
        this.messEmployeeService = messEmployeeService;
        this.visitorService = visitorService;
    }

    @Override
    public void run(String... args) {
        Authority admin = authority(AuthoritiesConstants.ADMIN);
        Authority user = authority(AuthoritiesConstants.USER);

        createUser(DEMO_ADMIN_LOGIN, "Demo", "Admin", "Admin123!", Set.of(admin, user));
        createUser(DEMO_USER_LOGIN, "Demo", "User", "User123!", Set.of(user));

        if (hostelRepository.count() == 0) {
            seedSampleData();
        }
    }

    private Authority authority(String name) {
        return authorityRepository.findById(name).orElseGet(() -> {
            Authority a = new Authority();
            a.setName(name);
            return authorityRepository.save(a);
        });
    }

    private void createUser(String email, String firstName, String lastName, String password, Set<Authority> roles) {
        if (userRepository.findOneByLogin(email).isPresent()) {
            return;
        }
        User u = new User();
        u.setLogin(email);
        u.setEmail(email);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setPassword(passwordEncoder.encode(password));
        u.setActivated(true);
        u.setLangKey("en");
        u.setAuthorities(new HashSet<>(roles));
        userRepository.save(u);
        LOG.info("Demo account created: {} {}", email,
                roles.stream().map(Authority::getName).sorted().toList());
    }

    private void seedSampleData() {
        LocalDate today = LocalDate.now();

        Long hostelId = hostelService.create(new HostelCreateDTO(true, "Sunrise Student Hostel", "Tashkent, Chilonzor", 6)).hostelId();
        hostelService.create(new HostelCreateDTO(false, "Old Campus Hostel", "Fergana", 20));

        Long floor1 = floorService.create(new FloorCreateDTO(1, hostelId)).floorId();
        Long floor2 = floorService.create(new FloorCreateDTO(2, hostelId)).floorId();

        Long r101 = roomService.create(new RoomCreateDTO(101, 2, CleaningStatus.CLEAN, floor1)).roomId();
        Long r102 = roomService.create(new RoomCreateDTO(102, 3, CleaningStatus.DIRTY, floor1)).roomId();
        Long r103 = roomService.create(new RoomCreateDTO(103, 2, CleaningStatus.CLEAN, floor1)).roomId();
        Long r201 = roomService.create(new RoomCreateDTO(201, 2, CleaningStatus.IN_PROGRESS, floor2)).roomId();
        roomService.create(new RoomCreateDTO(202, 4, CleaningStatus.CLEAN, floor2));
        roomService.create(new RoomCreateDTO(203, 1, CleaningStatus.CLEAN, floor2));

        Long s1 = studentService.create(new StudentCreateDTO("Aziz Karimov", 19, "+998901112233", today.minusYears(19).withDayOfYear(40), r101)).studentId();
        Long s2 = studentService.create(new StudentCreateDTO("Dilnoza Rahimova", 20, "+998902223344", today.minusYears(20).withDayOfYear(120), r101)).studentId();
        Long s3 = studentService.create(new StudentCreateDTO("Jasur Toshmatov", 21, "+998903334455", today.minusYears(21).withDayOfYear(200), r102)).studentId();
        Long s4 = studentService.create(new StudentCreateDTO("Madina Yusupova", 18, "+998904445566", today.minusYears(18).withDayOfYear(15), r103)).studentId();
        studentService.create(new StudentCreateDTO("Sardor Aliyev", 22, "+998905556677", today.minusYears(22).withDayOfYear(300), r201));

        BigDecimal monthly = new BigDecimal("450000.00");
        Long f1 = feeService.create(new FeeCreateDTO(monthly, FeeStatus.PAID, today.withDayOfMonth(1), s1)).feeId();
        Long f2 = feeService.create(new FeeCreateDTO(monthly, FeeStatus.PARTIAL, today.withDayOfMonth(1), s2)).feeId();
        feeService.create(new FeeCreateDTO(monthly, FeeStatus.UNPAID, today.minusMonths(1).withDayOfMonth(1), s3));
        feeService.create(new FeeCreateDTO(monthly, FeeStatus.UNPAID, today.plusMonths(1).withDayOfMonth(1), s4));

        paymentService.create(new PaymentCreateDTO(monthly, today.minusDays(3), PaymentMethod.CARD, PaymentStatus.PAID, s1, f1));
        paymentService.create(new PaymentCreateDTO(new BigDecimal("200000.00"), today.minusDays(1), PaymentMethod.CASH, PaymentStatus.DUE, s2, f2));

        furnitureService.create(new FurnitureCreateDTO("Bed", 2, FurnitureStatus.OK, r101));
        furnitureService.create(new FurnitureCreateDTO("Desk", 2, FurnitureStatus.OK, r101));
        furnitureService.create(new FurnitureCreateDTO("Chair", 1, FurnitureStatus.BROKEN, r102));
        furnitureService.create(new FurnitureCreateDTO("Wardrobe", 1, FurnitureStatus.OK, r103));

        Long messId = messService.create(new MessCreateDTO(new BigDecimal("12500000.00"), "07:00-09:00, 12:00-14:00, 18:00-20:00", hostelId)).messId();
        messEmployeeService.create(new MessEmployeeCreateDTO("Gulnora Ismoilova", "+998907778899", new BigDecimal("4500000.00"), "Tashkent, Yunusobod", messId));
        messEmployeeService.create(new MessEmployeeCreateDTO("Bekzod Nurmatov", "+998908889900", new BigDecimal("3800000.00"), "Tashkent, Sergeli", messId));

        visitorService.create(new VisitorCreateDTO("Karim Karimov", LocalTime.of(15, 0), LocalTime.of(17, 30), today.minusDays(2), s1));
        visitorService.create(new VisitorCreateDTO("Nodira Rahimova", LocalTime.of(11, 0), LocalTime.of(12, 0), today.minusDays(1), s2));

        hostelService.addExpense(hostelId, "Electricity bill", new BigDecimal("3200000.00"), today.withDayOfMonth(1));
        hostelService.addExpense(hostelId, "Cleaning supplies", new BigDecimal("850000.00"), today.minusDays(5));
        hostelService.addExpense(hostelId, "Internet", new BigDecimal("600000.00"), today.minusMonths(1));

        LOG.info("Demo sample data created: 2 hostels, 2 floors, 6 rooms, 5 students, fees, payments, furniture, mess, visitors, expenses");
    }
}
