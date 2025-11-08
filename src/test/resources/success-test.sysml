package SuccessTest {

    part def TestPart {
        attribute mass : Real;
        attribute name : String;
        attribute enabled : Boolean;
        attribute count : Integer;
        attribute value : Natural;
        attribute score : Positive;
    }

    part def SpecializedPart :> TestPart {
        attribute description : String;
        attribute precision : Real;
    }
}