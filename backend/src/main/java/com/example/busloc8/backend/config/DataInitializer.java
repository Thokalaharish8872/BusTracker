package com.example.busloc8.backend.config;

import com.example.busloc8.backend.dto.LocationUpdateRequest;
import com.example.busloc8.backend.model.Bus;
import com.example.busloc8.backend.model.User;
import com.example.busloc8.backend.repository.BusRepository;
import com.example.busloc8.backend.repository.UserRepository;
import com.example.busloc8.backend.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BusRepository busRepository;
    private final LocationService locationService;

    @Override
    public void run(String... args) {
        initUsers();
        initBuses();
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            log.info("Seeding default users...");

            // 1 = STUDENT, 2 = DRIVER, 3 = ADMIN
            User student = User.builder()
                    .email("student@ace.edu")
                    .password("123456")
                    .fullName("Harish Thokala")
                    .phone("9876543210")
                    .userType(1)
                    .assignedBusNumber("08")
                    .build();

            User driver = User.builder()
                    .email("driver@ace.edu")
                    .password("123456")
                    .fullName("Suresh Kumar")
                    .phone("9876543211")
                    .userType(2)
                    .assignedBusNumber("08")
                    .build();

            User admin = User.builder()
                    .email("admin@ace.edu")
                    .password("123456")
                    .fullName("Transport Administrator")
                    .phone("9876543212")
                    .userType(3)
                    .build();

            userRepository.save(student);
            userRepository.save(driver);
            userRepository.save(admin);
            log.info("Default users seeded (student@ace.edu, driver@ace.edu, admin@ace.edu).");
        }
    }

    private void initBuses() {
        if (busRepository.count() == 0) {
            log.info("Seeding college buses with real route data...");

            Bus bus1 = Bus.builder()
                    .busNumber("01")
                    .numberPlate("TS19A6514")
                    .driverName("Rajesh Sharma")
                    .source("Uppal")
                    .destination("Ace Engineering College")
                    .route("Uppal - Boduppal - Ghatkesar - ACE")
                    .boardingTime("8:25 AM")
                    .arrivalTime("9:20 AM")
                    .stops(8)
                    .startLatitude(17.40266368465565)
                    .startLongitude(78.55544544478455)
                    .polyline("{_fiBoym~MUOUA{BVUaECCmBD[DQ_A{ArAg@m@m@[Ha@nAcHh@qDp@aEf@uA`@kAXk@d@i@\\WTOh@]n@WpAo@v@e@l@]f@S~@IhAG@{DAsCDkFE{B@}GC}E@wCCuHC}EC_CC}@Cc@MsA_@iCw@aFKaAEqABa@|A}Kv@kGf@oCFy@?sAEw@Oy@KWW_@m@m@kBcBu@u@s@_A{@kAw@qAoAqBU_@w@iB_@cA_@oAs@mDa@gC_A}E{@_E_@kBeAqE}AcHsB}I{AiHqAcHk@cCiBqJ]yAm@{B{@uCeAeDiA}D}AcG{@eDaA}Da@sA_DkKa@{AU{AEe@A_ARyCRmCDoBKqA]iB{AsFUgAmAoGkAgG_@kBi@}AgAiC{AyCyGmMo@uASi@Ke@UuAY{CWiCQsB_@aFKmDG_DSsE_AaNS}Aa@iBk@{AoAwByI{NgCkE}BuDqA_Cs@gBw@aCeCkHqBeHW{@k@{AcBiDaDkG{@aB}CwFkDgGwB_D_DgEuBgCuBuB{@q@_Am@yAw@_CqAyAiAaBeBuAqBc@y@i@wA}@_DaEkOuBwH{@eDoAaFkAwDo@aBsAgCaAyAe@m@_CoCqEoFqEkFyAiB}BwC]i@y@gB{@eCo@iD]SOCUCm@p@MRGKe@m@qBmCuBsCsAiBwA{BwCeFyDqGq@y@{@{@aAs@}A{AuCsCaDyC_C{Bi@k@^q@|AwBfAwBrBcE~@eBh@q@zCsBn@_@p@u@Xq@^{CTqCb@uDTwBLeAr@kBlA}Cr@_BvAmDVg@j@qAlAsBx@_ApBiB|@u@Zc@Zg@Xy@lAiF\\iBfB}IdA}DrBoG`AcCf@sARw@j@oBVa@VUl@c@`@MtBSfD_@xDe@fDa@dAInAQxBU^GRKXUR[H_@DUBSGc@K_A@i@Fm@\\c@TSb@WjBwAxCwBh@[b@KfAUv@Kd@Gn@CfBKfCOhAIxBU~KaDhA_@hAm@f@a@^c@`@o@~AwDYc@g@g@}CyCwAuAsBiBcCmB{@o@uA{@sGcDuDuBiDkBgEkC_Ao@cB_AoCiAkBi@oCa@GP@FI|@Qd@EPYfAIj@")
                    .build();

            Bus bus8 = Bus.builder()
                    .busNumber("08")
                    .numberPlate("TS14A3467")
                    .driverName("Suresh Kumar")
                    .source("JNTU")
                    .destination("Ace Engineering College")
                    .route("JNTU - Kukatpally - Secunderabad - ACE")
                    .boardingTime("7:50 AM")
                    .arrivalTime("9:10 AM")
                    .stops(15)
                    .startLatitude(17.341067700085553)
                    .startLongitude(78.56102888760826)
                    .polyline("y|yhBo}n~MB]d@@UfD]lE_@`CgAhC}AzCyC~D}BnDkAvBaAxAUTiEpHuC`FOJm@~@gAhBkAvAQLGECWnBeCoAgAaEyCoHoFgCuBcHgFkAu@yBy@cCo@}EcAoPeD}Co@yDm@wDc@uAMw@?eCJoCZmG|@uCRoGH{Rg@}FQaEUQFEDO@mJYcFOsDMc@A@[B_@R@`ADbADN?ByBCoAM}ECsAHs@bAoF\\kA~BiG`D_IdBqEv@qBr@}BjAcDNaA@aAQiAYU{@SWYGo@H{BRy@vAeC~FiLzBqEhAmCj@gCdC_K^}AhAeGzC{Q|@{Ef@eDzAmLb@{CxAkDf@wAd@sBlA}FHqAQaFy@sJKaAAkAb@{B`@iA\\m@XK|@@pBN|AH^Gn@[r@s@d@m@Xq@rA}ENuBD}Ap@eFh@uC~@mCbB_Dh@u@|AwBh@y@l@e@xEcDrBoAxCy@vBgB~AoBvDiI}BgNmA}GMcAEwAHuEGm@WcAw@yCQw@OwAS_Bg@k@sBuAw@a@mA_@aAYe@W{AmBe@o@MSa@k@FUPs@Tu@f@gBbBkFnDgLh@uCHsAYaIQ_GBgB~A{L`A_HjDoR^wB?qAS{JAgBDkA@}@UcAaB}BeEaG}DuFQy@WaBqAoLWmAa@k@oCsBeCoAyBaAs@c@Yi@w@cDgAiF_AcFqAgFiGsUm@sBe@kA{EeKoGmNiAaCc@_BYkDc@kIGyCLsAZkAp@}BvAkFL}@@cD?oKEoGAaDKkAyA_Gq@qBu@y@gCgBcEwCoAkAe@uAi@aEg@iDc@w@yAsBe@s@S[wEc@m@KSGOIYF_I{@gWmCsVcCig@gFmE_@aLk@}EG_H@kJVgL~@qInA}Dn@YaCQmAiDj@}JbBqB\\yKnBkSlDcDl@Ei@Ce@EYa@g@q@u@cAaBc@i@eAq@_BaASy@Ue@i@k@qGmGu@i@kAWcASeAGw@KuAGgFA[Di@MsBONOb@c@jAgAnBmBxAwB`@iA~@wGl@{CdAqE?c@Ka@[iAa@}@e@sE_@}CMeCBo@n@qHHwBR}@l@c@Re@Jy@TaAC{ALiBQcBDiCGa@g@u@gCsDKSMy@UyAaAqCs@mCAwAIu@I_CUIo@g@i@wA}@oB_@u@SaAIUuAGeCh@[De@@}C{@aB_@gFoAyBYs@@{BEoAQ{@QiAm@cAy@g@SaAkA}CyCkE_E_E}CqGmD{F{C}G}DeDuB{C}AcEuAoCa@EXI|@Qd@_@xAIj@")
                    .build();

            Bus bus22 = Bus.builder()
                    .busNumber("22")
                    .numberPlate("TS07A1654")
                    .driverName("Ramesh Varma")
                    .source("Raigiri")
                    .destination("Ace Engineering College")
                    .route("Raigiri - Bhongir - Bibinagar - ACE")
                    .boardingTime("6:55 AM")
                    .arrivalTime("9:15 AM")
                    .stops(12)
                    .startLatitude(17.51949591331333)
                    .startLongitude(78.92110529559483)
                    .polyline("}w|iBygu`N{AcBJQ|@~@nAvAj@p@nBfCbAvA|A`CdCdE~BzE|ArDvBdG|@rCbBjHr@zDTvAd@tDZxC^|Ev@rNVlENbCZ|Bf@dCd@|AbAfCn@nAx@rAn@|@lArAzAvAbBlAjAp@rAn@bOdGpQhHlAj@rAr@pAz@jBbBfBlBbAtAz@|An@pAXr@l@jBt@fDVnBPzBDdDErCKtAYbCuBhNaCxNaC|OsH|e@q@hEkBzLc@nEOtBQhFEfHPvH`BzVfAxONbDFh@d@xDpAvIPvAXzDb@fHFfAP`BTvA\\pApAfD`DpHnAzCdFnLtCrGlLdXt@vAbAzAnAxAtDvDhCdCz@z@nA|AxCdEzBzD`@z@jBbEhCzFzDlIbIvQdC|F^bA|CpIhAjCn@pB|@dDVjAtBdIdA`Ex@tD~AdH^`Cp@nGz@xD`@dAd@dAf@z@|EbHlD`FnBtCdBrC~BtDrBjDx@vBXfAX`BL~@V|C`Bx]TzC`@zBh@|An@jA\\f@pBxBxAxAlAlAvB`C~@pA`BlC|BfEtA~B`BrCl@pAh@|AZpALd@XpBLtBFpB\\fLj@fRhA~]l@nPb@|Nn@zRj@xPLtCVrEXrHv@zXh@lQj@vJFx@f@xHh@nIR~Af@lBj@pAv@tA`AzAhE|GhGzJnAdCpAfDTr@`@R^nAT|@TfARfAvAbJ`BxLFn@NhAhBw@x@g@^G`@IpAAh@Hf@n@BJb@j@p@p@d@f@`@\\z@l@r@j@f@j@R\\l@z@~@dAp@~@r@pAt@lAt@xATr@Lt@LbANbBD~AN\\RPRFh@LdAd@nAx@p@v@v@nAdAtAh@h@f@\\j@`@j@`@RZd@?v@B`B@\\H`@HlBr@rAj@n@^h@Hh@Dr@Cb@Q\\g@fBWr@Cb@?NETSj@i@bAcAL]VIr@Qn@A|@IlAMz@Ij@QxBy@nBs@lA[l@c@Q`@Qt@SfBMnAEVYbAo@vBo@vC[fBYtBWpB|AlBrAbAvB`BfAdArA|ApAzArDzC|C~Dt@bAnAnAlA|@PLjChAn@XhGtCxBb@hCb@RBGP@ROdAO^Mp@MXIj@")
                    .build();

            busRepository.save(bus1);
            busRepository.save(bus8);
            busRepository.save(bus22);

            // Pre-seed live initial locations
            locationService.updateLocation(LocationUpdateRequest.builder()
                    .busNumber("01")
                    .driverEmail("rajesh@ace.edu")
                    .latitude(17.40266368465565)
                    .longitude(78.55544544478455)
                    .speed(35.0)
                    .heading(90.0f)
                    .build());

            locationService.updateLocation(LocationUpdateRequest.builder()
                    .busNumber("08")
                    .driverEmail("driver@ace.edu")
                    .latitude(17.341067700085553)
                    .longitude(78.56102888760826)
                    .speed(42.5)
                    .heading(45.0f)
                    .build());

            log.info("Buses seeded successfully.");
        }
    }
}
