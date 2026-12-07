# Chapter 8 — Program Specification: exercise answers

Exercises from [§8.6 Exercises](../../08-program-specification.md#86-exercises).

Diagrams:

- Class diagram: [plantuml/exercises/library-uml-starter.puml](../../plantuml/exercises/library-uml-starter.puml)
- Sequence diagram for Question 2: [plantuml/exercises/library-place-hold-sequence.puml](../../plantuml/exercises/library-place-hold-sequence.puml)

---

## Question 1: Noun–verb analysis and a UML class diagram

> *A **library** lets **members** borrow **items**. Each item has a **title** and a
> unique **catalogue number**. **Books** can be borrowed for three weeks; **DVDs** can
> be borrowed for one week. Some items are **reference-only** and cannot be
> borrowed at all. Members log in with a **member number** and can place a
> **hold** on an item that is currently **on loan**. **Librarians** can add new
> items to the **catalogue** and can waive a member's **late fee**.*

### 1. Nouns → candidate classes

| Noun | Decision | Why |
|---|---|---|
| member | **class `Member`** | a kind of person the system has to remember |
| item | **abstract class `Item`** | the general thing the library has; never created directly |
| book | **class `Book`** | a kind of item (see step 3 for why it is still a class) |
| DVD | **class `DVD`** | a kind of item |
| reference-only (item) | **class `ReferenceItem`** | an item that supports fewer operations |
| hold | **class `Hold`** | it must be remembered after it is placed, and it links a member to an item |
| librarian | **class `Librarian`** | a second kind of user with different responsibilities |
| catalogue | **class `Catalogue`** | the collection that items are added to and looked up in |
| on loan → loan | **class `Loan`** | "on loan" needs a due date, a borrower and an item, so a loan is a thing of its own |
| library | rejected | it means the whole system; the `Catalogue` already plays its role |
| title | rejected → attribute of `Item` | just a value |
| catalogue number | rejected → attribute of `Item` | just a value (the key for finding an item) |
| member number | rejected → attribute of `Member` (via `User.id`) | just a value |
| late fee | rejected → attribute of `Member` | a single amount the member owes |
| three weeks / one week | rejected → `loanPeriodDays` value | attribute values, not classes |

### 2. Verb phrases → responsibilities

| Verb phrase | Responsibility | Class |
|---|---|---|
| borrow (an item) | `borrow(member, today) : Loan` | `Borrowable` (implemented by `BorrowableItem`) |
| can be borrowed for three weeks / one week | `getLoanPeriodDays() : int` | `Borrowable` |
| cannot be borrowed at all | *no* `borrow` method | `ReferenceItem` does not implement `Borrowable` |
| log in (with a member number) | `logIn(id) : boolean` | `User` |
| place a hold | `placeHold(item)` / `placeHold(member) : Hold` | `Member` and `Borrowable` |
| (is) currently on loan | `isOnLoan() : boolean` | `Borrowable` |
| add new items to the catalogue | `addItem(item)` | `Catalogue` (called by `Librarian.addItem`) |
| waive a member's late fee | `waiveLateFee()` | `Member` (called by `Librarian.waiveLateFee`) |

Two responsibilities that are not verbs in the spec but turn out to be needed
are finding an item (`Catalogue.findItem`) and returning one
(`Borrowable.returnItem`). Question 2 shows why.

### 3. Inheritance vs. interfaces

**Reference-only items vs. borrowable ones → an interface.** A reference-only
item cannot be borrowed *at all*. If `borrow` were on `Item`, every
`ReferenceItem` would carry a method that has to throw an exception or do
nothing. Putting the borrowing operations in a `Borrowable` interface means
only items that really can be borrowed have them. Trying to borrow a
reference item then becomes a compile-time error.

**Books vs. DVDs → mostly a field.** Books and DVDs differ only in their loan
period, so the behaviour lives once in an abstract `BorrowableItem`, which has a
`loanPeriodDays` field. `Book` and `DVD` stay as small subclasses whose
constructors just pass 21 or 7 to `super`. Keeping them as classes costs almost
nothing and leaves room for differences the spec will likely add later (an
author for books, a runtime for DVDs). If nothing like that ever appears, it
would be just as reasonable to delete them and create
`new BorrowableItem(title, number, 21)` directly.

**Member and Librarian → a common abstract `User`.** Both are people who use the
system and need some kind of ID to log in. The spec only says that *members* log
in with a member number, and it says nothing about how librarians are
identified. So this supertype is an assumption, and it is worth confirming with
whoever wrote the spec. If librarians turn out to sign in a completely different
way (staff single sign-on, say), the supertype should go.

### 4. Class diagram

See [library-uml-starter.puml](../../plantuml/exercises/library-uml-starter.puml).
In summary:

- `Item` ← `BorrowableItem` ← `Book`, `DVD`; and `Item` ← `ReferenceItem`
- `BorrowableItem` implements `Borrowable`
- `User` ← `Member`, `Librarian`
- `Catalogue` has many `Item`s
- `BorrowableItem` has 0..1 current `Loan` and many `Hold`s
- `Member` has many `Loan`s and `Hold`s
- `Loan` and `Hold` each link one `Member` to one `BorrowableItem`

---

## Question 2: Scenario walk-through

> A member places a hold on an item that is currently on loan.

**First pass** (against a first draft that had only `Item`, `Book`, `DVD`,
`ReferenceItem`, `Member`, `Librarian`):

1. The member wants to put a hold on an item with a given catalogue number.
   **Gap:** no class can find an item by its number. → Add `Catalogue` with
   `findItem(catalogueNumber)`. Restart.

**Second pass:**

1. `Catalogue.findItem(n)` returns the item. ✔
2. The member asks the item to accept a hold. **Gap:** a reference-only item
   must never accept a hold, since it cannot be borrowed, so a hold makes no
   sense. → Put `placeHold` on `Borrowable` rather than `Item`. Restart.

**Third pass:**

1. `Catalogue.findItem(n)` returns the item. ✔
2. `member.placeHold(item)` calls `item.placeHold(member)` on the `Borrowable`. ✔
3. The item checks that it is currently on loan. **Gap:** nothing records that.
   → Add `Loan` (borrower, due date). `BorrowableItem` keeps its `currentLoan`
   and answers `isOnLoan()` with `currentLoan != null`. The loan has to be
   cleared when the item comes back, so `returnItem()` is added too. Restart.

**Fourth pass:**

1–3. as above ✔
4. The item creates a `Hold` for this member. **Gap:** the hold has to be
   *remembered* until the item is returned. → `BorrowableItem` keeps a
   `List<Hold>`, in order, so the first person waiting gets it first. Restart.

**Fifth pass:**

1–4. as above ✔
5. The member should be able to see their own holds. → `Member` also keeps a
   list of its `Hold`s, and `Hold` points back to both the member and the item. ✔

The fifth pass got all the way through without changes, so the design has
**stabilized**. The [sequence diagram](../../plantuml/exercises/library-place-hold-sequence.puml)
shows this final pass. Every message in it is a method on the class diagram.

### Who should know whether an item is currently on loan?

| Candidate | Makes easy | Makes awkward |
|---|---|---|
| **The item** (`BorrowableItem.currentLoan`), *chosen* | `item.isOnLoan()` is a single field check right where the hold is placed; the item can enforce "only one loan at a time" itself | listing every overdue loan in the library means going through every item; the item and the member both hold a reference to the same `Loan` and must be kept in sync |
| **The member** (`Member.loans`) | "what does this member have out?" and the member's late fee are easy | asking "is this item on loan?" means searching through *all* members, which is slow and puts the knowledge in the wrong place |
| **A separate `LoanRegistry` / `Catalogue`** (a map from item to its current loan) | one place holds every loan, so overdue reports and "one loan per item" are easy and there is nothing to sync | every check goes through an extra object, and `Item` is no longer responsible for its own state |

I chose the item because the scenario in this question, and borrowing in
general, always starts from a specific item. If the library later needs
reports across all loans, moving to a `LoanRegistry` would be the natural
refactoring.

---

## Question 3: From a user story to a use case

> **User story:** As a student, I want to reserve an available study room for a
> particular time so that my group has a place to meet.

**Use Case: Reserve a Study Room**

**Primary actor:** Student

**Preconditions:**

- The student is signed in.
- The student has selected a room, a date, and a time slot.

**Trigger:** The student asks to reserve the selected room for the selected time.

**Success outcome:** A reservation for that room and time is recorded in the
student's name, no other reservation overlaps it, and the student sees a
confirmation.

**Main success scenario:**

1. The student asks to reserve the selected room for the selected date and time.
2. The system checks that the room is still available for that time.
3. The system records the reservation for the student.
4. The system shows the student a confirmation with the room, date and time.

**Extensions:**

- **2a.** The room has been reserved by someone else since the student selected it.
  1. The system explains that the room is no longer available at that time.
  2. The system does not record a reservation. The student can choose another
     room or time, and the use case ends.
- **2b.** The selected time is already in the past (for example, the student left
  the page open for a long time).
  1. The system explains that reservations can only be made for future times.
  2. The system does not record a reservation, and the use case ends.

  *What the student observes:* an explanation and no confirmation.
  *System state:* unchanged.
- **3a.** The system cannot record the reservation.
  1. The system explains that the reservation was not made and that the student
     may try again.
  2. The use case ends with no reservation recorded.

**Review against the checklist:**

- *One user goal?* Yes: reserving one room for one time. Cancelling and
  viewing reservations would be separate use cases.
- *Preconditions as facts?* Yes. Signing in and choosing the room are
  assumed, not performed here.
- *Each main step is an actor action or an observable system responsibility?*
  Yes.
- *Failure paths separated?* Yes. They are extensions tied to steps 2 and 3.
- *Testable success outcome?* Yes. A test can check that the reservation exists,
  that nothing overlaps it, and that a confirmation is shown.
- *No premature UI, class, method or database details?* Yes. There are no
  buttons, class names, or tables.

**Scope check:** "As a student, I want to manage all of my room bookings" is an
epic, because it covers reserving, viewing and cancelling. "Build the
room-booking form" is an implementation task, because it says nothing about who
benefits or why. The exercise story sits in between: it is one goal that can be
implemented and turns into exactly one use case.
