package 'SimpleVehicleSystem';

import ScalarValues::*;

part def Vehicle {
    attribute mass: MassValue;
    attribute speed: Real;

    part engine: Engine;
    part transmission: Transmission;
}

part def Engine {
    attribute power: PowerValue;
    attribute displacement: Real;

    port fuelIn: FuelPort;
    port powerOut: PowerPort;
}

part def Transmission {
    attribute gearRatio: Real[5];

    port inputPort: PowerPort;
    port outputPort: PowerPort;
}

port def FuelPort {
    attribute flowRate: Real;
}

port def PowerPort {
    attribute torque: TorqueValue;
    attribute rotationalSpeed: Real;
}

part myVehicle: Vehicle {
    attribute mass = 1500.0 [kg];
    attribute speed = 0.0 [m/s];

    :>> engine.power = 150.0 [kW];
    :>> engine.displacement = 2.0 [L];

    // 故意拼写错误的引用，用于测试拼写检查功能
    // part brokenPart: Devcie;  // 应该是 Device
}

constraint speedLimit {
    myVehicle.speed <= 120.0 [m/s]
}

requirement safetyRequirement {
    doc /* 车辆安全要求 */

    require constraint speedLimit;
    require engine.power > 50.0 [kW];
}