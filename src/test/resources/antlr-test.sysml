package TestPackage;

part def TestPart {
    attribute value : Real;
    attribute name : String;
}

port def TestPort {
    in attribute input : Real;
    out attribute output : String;
}

part def AnotherTestPart : TestPart {
    attribute count : Integer;
}