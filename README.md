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

## Task 4: Packages and implementation mapping

The design is organised into five namespaces with inward-pointing dependencies (see `diagrams/task4-packages.mmd`):

| Namespace | Contents | Depends on |
|---|---|---|
| `web` | `LoanController`, `MemberController`, DTO records (`LoanDto`, `MemberDto`) | service |
| `service` | `LoanService`, `FineService`, `NotificationService` | domain only |
| `domain` | entities, records, value objects, sealed `BorrowResult`, repository/notification/payment/fee **ports** (interfaces) | nothing (JDK + Jakarta Persistence only) |
| `repository` | Spring Data adapters (`JpaLoanRepository`, `JpaMemberRepository`, `JpaCopyRepository`) | domain (realises the ports) |
| `infrastructure` | `EmailChannel`, `SmsChannel`, `StripePaymentGateway` | domain (realises the ports) |

Rules enforced by the package structure:
* **No arrow leaves domain:** no domain class references a class outside the domain package.
* **Service never points at repository or infrastructure:** use cases talk to domain ports; Spring Data adapters and infrastructure adapters realise those ports.

The domain package is implemented in Java 25 with records, a sealed result type and JPA annotations. `MemberLoanLimitTest` (4 tests) and `FeePolicyTest` (4 tests) run with plain JUnit, no Spring context.

![Task 4 package diagram](diagrams/task4-packages.mmd)

### Diagram → Java → JPA translation

| Diagram element | Java construct | JPA annotation |
|---|---|---|
| `Member` abstract root | `abstract class Member` | `@Entity` + `@Inheritance(strategy = InheritanceType.JOINED)` |
| `Student` / `Staff` subtypes | `class Student extends Member` / `class Staff extends Member` | `@Entity` (joined subclass tables; subclass `id` is the FK to `member`) |
| `Member.email : Email` | `@Embedded private Email email` | `@Embedded` on field + `@Embeddable record Email` |
| `Money` value object (amount + currency) | `@Embeddable record Money` | `@Embeddable` (embed into any entity attribute with `@Embedded`) |
| `Book "1" *-- "1..*" Copy` composition | `List<Copy> copies`, whole creates the part | `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)` + `@JoinColumn(name = "book_isbn")` |
| `Copy` → `Book` multiplicity 1 | FK column `book_isbn` on `copy` | `@JoinColumn(name = "book_isbn", nullable = false)` (unidirectional one-to-many join column) |
| `Loan` → `Member` multiplicity 1 | `@ManyToOne Member member` | `@ManyToOne(optional = false)` |
| `Loan` → `Copy` multiplicity 1 | `@ManyToOne Copy copy` | `@ManyToOne(optional = false)` |
| `Copy.status : CopyStatus` | `private CopyStatus status` | `@Enumerated(EnumType.STRING)` |
| `Loan.id`, `Copy.barcode` primary keys | `@Id private UUID id` / `@Id private String barcode` | `@Id` |
| `Member.loans` navigable 0..* | `@OneToMany(mappedBy = "member") List<Loan> loans` | `@OneToMany(mappedBy = "member")` |

## Task 5: SOLID review of LibraryManager

The original class is kept in `library/legacy/LibraryManager.java`, marked `@Deprecated`. It is outside `src/` because it is a partial listing that does not compile. It declares eight operations (the task text says nine).

![Before](diagrams/task5-before.png)

### Smells

| Smell | SOLID | Why it is a problem |
|---|---|---|
| SQL, mail, SMS, payment, PDF and CSV in one class | SRP | Unrelated reasons to change all edit the same file. |
| `"STUDENT"` / `"STAFF"` string switch | OCP | A new member type means editing `borrow`. |
| Fields typed as `StripeClient`, `TwilioClient`, `JdbcTemplate` | DIP | Business rules depend on vendors and cannot be tested without them. |
| `if pref == 'SMS'` branch | OCP | A new channel means editing `sendOverdueNotices`. |
| Fine rate, cap and staff exemption hard-coded beside SQL | SRP, OCP | Changing pricing means editing the manager. |
| Fine rule lives in three places | SRP | No single owner, so the copies can drift apart. |
| Every client gets all operations | ISP | A caller that only borrows also depends on reports and payments. |

### After

![After](diagrams/task5-after.png)

This is the target design. Only `FineService.assess`, `DailyFeePolicy` and the bean are implemented in this task.

No service has more than four associations. `LoanService` reaches

### Deviations JPA forced on the model

1. **Entities cannot be records:** `Member`, `Student`, `Staff`, `Book`, `Copy`, `Loan` are ordinary (non-final) classes, not records — JPA requires a non-final class with a no-arg constructor to mutate fields via reflection. Only value objects and results are records (`Email`, `Money`, `LoanDto`, `MemberDto`, `Borrowed`, `Rejected`, `StandardFeePolicy`).
2. **Protected no-arg constructors:** every entity has a `protected Xxx()` constructor used only by JPA (e.g. `protected Member()`, `protected Student()`).
3. **Mutable collections are fields, not record components:** `loans` and `copies` are `ArrayList` fields initialised inline, because record components are final and JPA needs to populate the collection after construction.
4. **Joined inheritance key:** `student` and `staff` tables reuse `member.id` as primary key and foreign key (`references member`), so no surrogate key is generated for subtypes.
5. **Identifier assignment:** IDs are assigned by the application (`UUID.randomUUID()` in `Member.borrow`); no `@GeneratedValue` is used.
6. **Composition is unidirectional:** `Copy` does not navigate back to `Book`; the `@JoinColumn(name = "book_isbn")` lives on `Book.copies`, so the FK column physically resides on the `copy` table.

### Running

```bash
mvn -q test                                   # 4 + 4 domain tests, no Spring
mvn -q spring-boot:run -Dspring.jpa.show-sql=true   # H2, DDL logged to console
```