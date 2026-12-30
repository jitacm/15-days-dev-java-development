# ParcelTrace terminal replay

Use a fresh project copy with the supplied data and an empty output folder. Run Main and enter the following lines. Blank lines mean press Enter. The first entry tests recovery from invalid menu input.

```text
z
2
PT0
1
Mira
0000000001
Tara
0000000002
Nagpur
Wardha
2
100
EXPRESS
3
PT10016
DISPATCHED
Nagpur
Gate A
y
2
PT10016
4
5
6
```

## Captured output

Standard input was redirected, so prompts may share a line. The project root is shown as a dot where applicable. Durations, timestamps and worker order can vary.

```text
Local demonstration data loaded.
ParcelTrace | Book shipments and review each handoff

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Enter an integer from 1 to 6.
Choice: Tracking ID: Action declined: Unknown tracking ID.

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Sender: Sender phone: Receiver: Receiver phone: From: To: Weight kg: Distance km: STANDARD or EXPRESS: Booked PT10016 | INR 182.00

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Tracking ID: Current: BOOKED | Allowed: [DISPATCHED]
New status: Location: Remarks (optional): Record event [y/N]: Recorded Event[time=2026-12-29T14:42:27.216678530, status=DISPATCHED, location=Nagpur, note=Gate A]

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Tracking ID: PT10016 | Mira 0000000001 to Tara 0000000002
Nagpur to Wardha | 2 kg | 100 km | EXPRESS | INR 182.00
2026-12-29T14:42:27.167885656 BOOKED            Nagpur          Registered
2026-12-29T14:42:27.216678530 DISPATCHED        Nagpur          Gate A

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: ID        From            To              Status            INR
PT10001   Nagpur          Pune            BOOKED            415.00
PT10002   Mumbai          Delhi           DISPATCHED        1001.00
PT10003   Hyderabad       Bengaluru       IN_TRANSIT        365.00
PT10004   Wardha          Amravati        OUT_FOR_DELIVERY  185.25
PT10005   Chennai         Mumbai          DELIVERED         750.00
PT10006   Nagpur          Pune            DELIVERY_FAILED   604.50
PT10007   Mumbai          Delhi           BOOKED            820.00
PT10008   Hyderabad       Bengaluru       DISPATCHED        539.50
PT10009   Wardha          Amravati        IN_TRANSIT        192.50
PT10010   Chennai         Mumbai          OUT_FOR_DELIVERY  1040.00
PT10011   Nagpur          Pune            DELIVERED         515.00
PT10012   Mumbai          Delhi           DELIVERY_FAILED   1131.00
PT10013   Hyderabad       Bengaluru       BOOKED            465.00
PT10014   Wardha          Amravati        DISPATCHED        315.25
PT10015   Chennai         Mumbai          IN_TRANSIT        850.00
PT10016   Nagpur          Wardha          DISPATCHED        182.00

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Registered: 16
BOOKED             3
DISPATCHED         4
IN_TRANSIT         3
OUT_FOR_DELIVERY   2
DELIVERED          2
DELIVERY_FAILED    2
RETURNING          0
RETURNED           0
Total INR 9371.00

-- ParcelTrace --
1. Register New Parcel
2. Track Parcel
3. Update Shipment Status
4. View All Shipments
5. View Shipment Summary
6. Exit
Choice: Goodbye.
```
