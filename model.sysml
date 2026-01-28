package ElectricVehicleChargingSystem {
    import ScalarValues::*;
    import ISQ::*;
    import SI::*;

    // ==================== 值类型与单位 ====================
    value type PowerValue :> ISQ::Power;
    value type VoltageValue :> ISQ::ElectricPotential;
    value type CurrentValue :> ISQ::ElectricCurrent;

    // ==================== 需求 ====================
    requirement def <'REQ-01'> ChargingPowerReq {
        doc /* 系统必须能在 30 分钟内为电动汽车提供至少 50 kWh 能量 */
        attribute minEnergy : EnergyValue = 50 [kWh];
        attribute maxTime   : TimeValue   = 30 [min];
    }

    requirement def <'REQ-02'> SafetyReq {
        doc /* 充电过程中电流不得超过电缆额定值，且必须有接地保护 */
        require constraint { current <= cableRatedCurrent }
    }

    // ==================== 接口定义 ====================
    interface def ChargingInterface {
        end evSide: ~EVPort;
        end stationSide: ChargingStationPort;

        flow powerFlow: ElectricPower from stationSide to evSide;
        flow paymentSignal: PaymentData from evSide to stationSide;
    }

    interface def ElectricPower {
        flow electricPower: Real;
    }

    interface def PaymentData { }

    // ==================== 端口定义 ====================
    port def EVPort {
        ~conjugate ChargingStationPort;
    }

    port def ChargingStationPort {
        port powerOut: ~ElectricPowerPort;
    }

    port def ElectricPowerPort { }

    // ==================== 部件定义 ====================
    part def ElectricVehicle {
        attribute batteryCapacity: EnergyValue;
        attribute soc: Real [0..100];  // State of Charge (%)

        port chargingPort: EVPort;
    }

    part def ChargingStation {
        part powerElectronics: PowerElectronics;
        part paymentTerminal: PaymentTerminal;

        port gridConnection: ~GridPort;
        port chargingGun: ChargingStationPort;
    }

    part def PowerElectronics {
        attribute maxPower: PowerValue = 150 [kW];
    }

    part def PaymentTerminal { }

    port def GridPort { }

    // ==================== 系统结构 ====================
    part evChargingSystem: ChargingSystem {
        part ev: ElectricVehicle {
            attribute batteryCapacity = 75 [kWh];
        }

        part station: ChargingStation;

        connect ev.chargingPort to station.chargingGun
            through ChargingInterface {
                flow powerFlow.electricPower = station.powerElectronics.maxPower;
            }
    }

    part def ChargingSystem {
        part ev: ElectricVehicle;
        part station: ChargingStation;
    }

    // ==================== 用例 ====================
    use case def ChargeVehicle {
        subject station: ChargingStation;
        actor driver: Person;
        include PayForCharging;
    }

    use case def PayForCharging { }

    actor Person;

    // ==================== 状态机（EV 充电过程）===================
    state def EVChargingStates for ElectricVehicle::ev {
        state idle;
        state authenticating;
        state charging;
        state finished;
        state fault;

        initial -> idle;

        idle -> authenticating on connectGun [paymentAuthorized];
        authenticating -> charging on authorizationSuccess;
        authenticating -> idle on authorizationFailed;

        charging -> finished when soc >= 100;
        charging -> fault on overCurrent or overTemperature;

        finished -> idle on disconnectGun;
        fault -> idle on reset;
    }

    // ==================== 活动图（充电流程）===================
    action def PerformCharging {
        action authenticate = action paymentTerminal.authenticate();
        action supplyPower   = action powerElectronics.supplyPower();
        action monitor       = action powerElectronics.monitorParameters();

        if authenticate.success then {
            merge supplyPower;
            parallel {
                action chargeBattery;
                action monitor;
            }
            then send ChargingComplete() to ev;
        } else {
            send AuthorizationFailed() to driver;
        }
    }

    // ==================== 需求满足关系 ====================
    satisfy requirement ChargingPowerReq by evChargingSystem;
    satisfy requirement SafetyReq by station.powerElectronics;
}