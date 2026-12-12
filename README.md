# Tempest Hotel

A reservation reservation system that allows guests to browse available rooms, select their preferred dates, provide contact information, and complete their room bookings through an organized and user-friendly interface.

## Tempest Hotel Reservation System

## Requirements upon opening project on a new window :
*ENABLE MAVEN PROJECT*
- > Click yes to the Add Maven pop-up, if you press skipped, that's okay.
- > Check the root folder ( for the files beneath the src folder ), right click
    pom_xml, and check the bottom option, there will be a Maven option or 
    Add as Maven Project ( if you skipped step1 ).
- > If there is Maven Option, click it and press sync, top option. Add as  
    Maven Project will automatically sync.

*IMPORT SQL FOR DATABASE*
- > Click the option icon with four lines in the top - left, click file.
- > Click the Project Structure
- > Click Modules, in the three bars that appears choose Dependencies.
- > There should be a "+" sign or icon, click that, choose library and click java.
- > In the Root Folder of this which should be named Tempest-main, click the lib folder
- > Lastly, click the SQL file, press ok, and then click apply.
  
**Actors:**
- Guests 

**Use Cases:**
- Search and browse available rooms
- Select and book a reservation room
- Choose check-in and check-out dates
- Enter guest contact information
- Provide payment details
- Generate and view booking receipts

**Sequence Idea:**

reservation.RoomPanel Selection → Date Selection → Contact Information Form → Payment Details → Reservation Receipt

**Class Concepts:**
- **reservation.RoomPanel List** – Displays available reservation rooms in a scrollable panel, allowing guests to browse and select their preferred accommodation.
- **Calendar** – Allows guests to select their desired check-in and check-out dates.
- **Contact Information Form** – Collects the guest's necessary personal and contact details for the reservation.
- **Payment Details** – Handles the entry of payment information needed to complete the booking.
- **Receipt** – Displays the reservation summary and payment information after completing the booking.

**Designs Patterns**

Structural :
Decorator — `FooterDecorator` adds the shared footer around existing screens.

Facade — `BookingFacade` prepares booking charges and persists confirmed reservations, keeping that workflow out of the Swing coordinator and lessening the 
          the strain on the runReservation.java Class/File.

Creational :
Simple Factory — `PaymentMethodFactory` creates the selected payment strategy.

Behavioral :
Strategy — payment implementations share a `Payment` interface and can be selected at runtime.


## Project Description

Tempest Hotel aims to simplify the reservation reservation process by providing a step-by-step booking experience. Guests can browse rooms, choose their preferred stay dates, submit their contact information, and enter payment details. Once the process is completed, the system generates a receipt containing the reservation details as confirmation of the booking.

The system is designed to make reservation reservations more convenient, organized, and accessible for both guests and reservation personnel.

*Booking Flow*

1. `RunReservation` creates the room list and calendar. The guest selects stay dates and available room numbers.
2. `ContactInfoForm` collects guest details and submits a booking draft with the selected rooms.
3. `BookingFacade.prepareBooking` checks each room against the requested dates and prepares itemized charges in `ReservationDetails`.
4. `Payment_Details` uses `PaymentMethodFactory` to choose a `Payment` implementation. A successful demo payment prepares the receipt and calls back to `BookingFacade.confirmBooking`.
5. `BookingFacade.confirmBooking` creates one `ReservationRecord` per selected room and saves them through `ReservationDatabase`.
6. `Receipt_UI` shows the receipt. `ReceiptExporter` writes PDF or text files when the guest chooses to download it.
