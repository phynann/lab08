# Task 1: Domain model from the use cases

The use-case table was not present in the repository, so the noun decisions below use the nouns and behavior named in the task prompt.

| Noun | Decision | Reason |
|---|---|---|
| Book | class | A bibliographic work with its own identifying and descriptive data. |
| Copy | class | A physical, individually tracked instance of a book. |
| Isbn | class | A value object that identifies a book. |
| title | attribute of Book | Descriptive data belonging to a book. |
| authors | attribute of Book | A list of names describing who wrote the book. |
| published year | attribute of Book | Descriptive date information about a book. |
| barcode | attribute of Copy | Identifies an individual physical copy. |
| shelf | attribute of Copy | Records where a copy is located. |
| CopyStatus | class | Enumeration of the lifecycle states of a copy. |
| copy status | attribute of Copy | Captures the copy's lifecycle state using `CopyStatus`. |
| Member | class | A library user represented in lending transactions. |
| student | discard | Student-specific identity belongs to the later Task 3 model. |
| card | attribute of Member | A library card number identifies a member's borrowing card. |
| Email | class | A reusable validated email-address value object. |
| Loan | class | Records an issued book loan and its dates. |
| due date | attribute of Loan | The date by which the loan should be returned. |
| returned date | attribute of Loan | Records when a loan was returned; optional while the copy is out. |
| Reservation | class | Records a member's request for a book copy. |
| ReservationStatus | class | Enumeration of the progress states of a reservation. |
| reservation status | attribute of Reservation | Tracks reservation progress using `ReservationStatus`. |
| Fine | class | Records an amount owed and whether it has been paid. |
| fee policy | discard | It is a rule for calculating fees, not one of the requested domain records. |
| Money | class | A value object that keeps an amount and its currency together. |
| Librarian | class | A staff member who performs library operations in the use cases. |
| staff | discard | The generic staff category is outside this task's model; the use-case role is `Librarian`. |
| catalogue | discard | It is the collection of books and copies, not a separately stored domain object here. |
| notice | discard | It is a message sent to a user, not a persistent entity required by these use cases. |
| payment gateway | discard | It is an external system, not part of the library domain model. |
| payment | attribute of Fine | Payment completion is represented by the fine's `paid` flag in this task's scope. |

`Loan.returnedOn` is optional `[0..1]`: it is null while the copy is out. `Member.email` and `Librarian.email` use the `Email` value object.

Catalogue is the set of all books and copies, not a separate class in this model. Notice is a message that is sent, not a stored entity needed by these use cases. The payment gateway is an external service, not part of the library domain model.

![Task 1 domain class diagram](diagrams/task1-domain.png)

## Task 2: Associations, multiplicity and navigability

Book can reach its copies, and copies belong to one book record. This is aggregation rather than composition: a copy is part of a book's catalog offering, but it can be acquired, lost, or withdrawn independently, and deleting a bibliographic record must not implicitly delete the physical-copy record. A loan can be reached from its member for UC-03, and the bidirectional association also lets UC-04 navigate from a loan back to its member; this is a plain association because a member does not own the lifecycle of the loan and loan history is retained independently.

| Pair | Part exists alone? | Shared? | Who creates? | Delete cascades? | Decision |
|---|---|---|---|---|---|
| Book / Copy | No; a copy needs a book description. | No; a copy belongs to one book. | The library creates or acquires copies independently of creating the book record. | No; withdrawing or deleting a book record does not automatically delete a copy record. | Aggregation (`o--`); whole-part grouping, but not lifecycle ownership. |
| Member / Loan | No; a loan identifies the member responsible. | No; each loan has one member. | A loan is created as a lending transaction, not by the member as its owner. | No; loan history remains after a member record is removed. | Plain association; there is no whole-part lifecycle relationship. |

The Book-to-Copy association is navigable from Book to Copy. Member and Loan are navigable in both directions: the member can reach active loans for UC-03, and a loan can reach its member for UC-04. Other associations point from the record that needs to find the related object; Reservation queues for each Book are ordered first come, first served.

![Task 2 associations diagram](diagrams/task2-associations.png)

## Task 3: Generalization, interfaces and abstract classes

`Member` is modeled as an abstract class rather than an interface because `Student` and `Staff` share core state (`name`, `email`, and `activeLoans`), a protected constructor invariant, and concrete shared behavior (`canBorrow()`, which delegates polymorphically to `maxLoans()`) along a true *is-a* hierarchy where no generic `Member` should be instantiated directly. By contrast, `NotificationChannel` is modeled as an interface rather than an abstract class because `EmailChannel` and `SmsChannel` represent unrelated delivery mechanisms with no shared domain state or implementation—only a behavioral capability contract (`supports(ContactPreference)` and `send(Member, Notification)`) that decouples `NotificationService` from concrete providers and keeps implementations free to inherit elsewhere.

![Task 3 hierarchy diagram](diagrams/task3-hierarchy.png)
