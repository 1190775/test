# Index

1. **Introduction**
2. **State of the Art**
   1. Scheduling Algorithms
      - First-Come, First-Served (FCFS)
      - Greedy Algorithms
      - Brute Force Algorithms
      - Constraint Satisfaction Problems (CSP)
      - Genetic Algorithms
   2. Functional Programming in Scheduling
      - Immutability
      - Pure Functions
      - Higher-Order Functions
      - Lazy Evaluation
3. **Milestone 1 – MVP – First Come, First Served**
   - Domain
   - XML Reader (Converting Xml to the Domain)
   - ScheduleMS01
      - Get First Valid Schedule Period Algorithm
      - Availability Adjustment Algorithm
   - XMLWriter
   - Unit Tests
   - Functional Tests
4. **Milestone 2 – Property-based Tests**
   - Generators
      - Important Generators
   - Properties
      - All viva must be scheduled in the time intervals in which its resources are available
      - One resource cannot be overlapped in two scheduled viva
      - The total preference of the scheduled vivas must always equal the sum of the preferences of the individual vivas
      - The total number of scheduled vivas must be equal to the total number of vivas in the agenda
      - The resources of the agenda must have the same roles in the scheduled agenda
      - The schedule vivas must have the end time after the start time
5. **Milestone 3 – Preference Maximization**
   - Analysis
   - Approach Taken
      - Implementation
         - Greedy Algorithm
         - Brute Force Algorithm
   - Study of algorithm complexity
      - Brute Force Algorithm
      - Greedy Algorithm
      - Comparison
   - Results - Comparison of approaches
      - Comparison of Algorithms:
         - FCFS (First-Come, First-Served)
         - Brute Force
         - Greedy
      - Summary:
         - Performance
         - Solution Availability
         - Conclusions
   - Functional Tests
   - Unit Tests
   - Improvements for the future
6. **Conclusion**


# Introduction

Scheduling is a critical task in many academic and professional settings, often requiring the coordination of multiple participants and resources. In the context of MSc dissertation defenses, or viva voce, the challenge becomes even more complex due to the involvement of various roles (such as advisors, co-advisors, and jury members) and the necessity to accommodate their availability and preferences. This project addresses the problem of scheduling MSc dissertation defenses efficiently using functional programming techniques. The main objective is to design and develop an application in Scala that leverages immutable data structures and pure functions to produce an optimal schedule, considering the constraints and preferences of the participants.

The scheduling problem for viva voce is inherently NP-hard due to its combinatorial nature, where the goal is to find an optimal time slot that satisfies all constraints for each viva. The project is structured into multiple milestones, progressively increasing in complexity and refinement: starting with a basic first-come, first-served (FCFS) scheduling algorithm, advancing to property-based testing, and culminating in the application of greedy and brute force algorithms to maximize overall preferences.

# State of the Art
The scheduling problem has been extensively studied in the field of operations research, and various algorithms have been developed to address different types of scheduling issues. These include, but are not limited to, job-shop scheduling, flow-shop scheduling, and resource-constrained project scheduling. Each of these problems shares similarities with the viva scheduling problem but also presents unique challenges.

## Scheduling Algorithms

### First-Come, First-Served (FCFS):

- **Description**: The simplest scheduling algorithm where requests are processed in the order they arrive.
- **Application**: Used as a baseline for initial feasibility studies in the first milestone of this project.
- **Limitations**: Does not consider the optimization of resource preferences or conflicts beyond basic availability.

### Greedy Algorithms:

- **Description**: Make a series of choices, each of which looks best at the moment, aiming to find a good solution that is locally optimal at each step.
- **Application**: Applied in the third milestone to improve the scheduling by considering preferences and minimizing conflicts.
- **Limitations**: While efficient and straightforward, greedy algorithms do not always produce the globally optimal solution, especially in complex, constrained environments.

### Brute Force Algorithms:

- **Description**: Explore all possible combinations to find the optimal solution.
- **Application**: Used in the third milestone to ensure that the maximum preference value is achieved for the schedule.
- **Limitations**: Computationally expensive and impractical for large problem spaces due to the exponential growth of possible combinations.

### Constraint Satisfaction Problems (CSP):

- **Description**: Frameworks that solve problems by enforcing constraints and using techniques like backtracking, forward checking, and constraint propagation.
- **Application**: Suitable for problems where constraints are explicitly defined and need to be strictly adhered to.
- **Limitations**: Computationally expensive for large problem spaces.

### Genetic Algorithms

- **Description**: Evolutionary algorithms inspired by natural selection, evolving a population of candidate solutions through selection, crossover, and mutation.
- **Application**: Effective for complex optimization problems like scheduling, capable of exploring large search spaces and finding high-quality solutions.
- **Limitations**: Requires careful tuning of parameters and can be computationally intensive.

## Functional Programming in Scheduling

Functional programming (FP) is characterized by the use of immutable data structures and pure functions, which offer significant advantages in developing reliable and maintainable code for scheduling applications. Scala, as a hybrid functional programming language, provides robust features that are particularly well-suited for tackling scheduling problems:

### Immutability:

In FP, data structures are immutable, meaning once created, they cannot be modified. Enhances code safety and predictability, making it easier to reason about state changes and concurrency.


### Pure Functions:

Functions that always produce the same output for the same input and have no side effects. Simplifies debugging and testing, as functions are isolated and do not depend on external state.


### Higher-Order Functions:

Functions that take other functions as parameters or return them as results. Enables flexible and reusable code, allowing for elegant composition of complex operations.

### Lazy Evaluation:

Evaluation of expressions is delayed until their values are needed. Can improve performance by avoiding unnecessary computations.

In this project, Scala was chosen for its strong support for functional programming paradigms, which aligns well with the requirement to handle immutable data and pure functions. The development process involved using Scala's rich type system, pattern matching, and powerful collections library to implement the scheduling algorithms efficiently and effectively.


## Milestone 1 – MVP – First Come, First Served

In this initial milestone, we focus on creating a Minimum Viable Product (MVP). Our objective is straightforward: to implement a scheduling algorithm based on the "First Come First Served" (FCFS) principle. Each dissertation defense will be scheduled to the earliest available time slot where all necessary resources are free. The success of this milestone hinges on our ability to schedule all vivas without conflicts, laying the foundation for more sophisticated scheduling techniques in subsequent milestones.
This includes the ability to load the domain model from the input files, and to write back the schedule into the output xml file.

### Domain

Our project's domain model encapsulates the scheduling of MsC dissertation defenses, known as "vivas." It comprises:

- **Agenda** : The agenda is the starting point of the domain, being the list of Vivas to be scheduled and the duration of each one.


- **Viva** : Each viva includes a title, student presenter, and a jury panel featuring a list of roles like President, Advisor, CoAdvisor and Supervisor.


- **Resources** : Resources encompass teachers and external individuals, each assigned roles crucial to the defense process. Containing the following information: resource id, resource name, resource type (teacher or external), and it's list of availabilities.


- **Availability** : Resources have defined time intervals of availability, alongside numeric preference values, shaping scheduling decisions.


- **Viva Scheduled** : Represents finalized viva schedules, factoring in resource preferences and availability, optimizing the defense schedule. It has all the belonging to the Viva, plus the result of the scheduling hours and the total preference.


- **Schedule** : This is the final result, being the aggregation of the scheduled vivas.


Some validations to this domain were applied, for example:  ids and names must not be empty,
dates should be well formatted and the availability start date should be before the end date, as well as the duration of each viva in the agenda.
Each viva contains one mandatory President and one mandatory Advisor, both teachers, 
with the Supervisor being external, and availability preferences must fall within the numeric range of 1 to 5.


Some of these domain validations were attempted to be created through the use of opaque types, serving as example the AvailabilityPreference:

```scala
opaque type AvailabilityPreference = Int

object AvailabilityPreference:

def from(pre: String): Result[AvailabilityPreference] =
  Try(pre.toInt) match
case Success(parsedInt) => if (parsedInt < 1 || parsedInt > 5) Left(InvalidPreference(pre)) else Right(parsedInt)
case Failure(_) => Left(InvalidPreference(s"Failed to parse preference to integer: $pre"))
```

### XML Reader (Converting Xml to the Domain)

In order to read the xml input fail and create our domain in the application,
we used some of the methods provided by professor, such as the fromAttribute(),
fromNode() and traverse().

Besides this, we used for with yield which is an immutable way of generates the values needed that will
be used in the end to create a final object, this is useful as in case of a DomainError, it  is propagated and skips
the rest of the work. As example of this:

```scala
def vivas(xml: Node, resources: Seq[Resource]) =
    traverse((xml \ "viva"), viva(_, resources))

  def viva(xml: Node, resources: Seq[Resource]): Result[Viva] =
    for
      titleN <- fromAttribute(xml, "title")
      title <- VivaTitle.from(titleN)
      studentN <- fromAttribute(xml, "student")
      student <- Student.from(studentN)
      rls <- roles(xml, resources)
    yield Viva(title, student, rls)
```

We also tried to make methods as generic as possible, for example the 
role and resource method, that will receive the RoleType and ResourceType respectively.

### ScheduleMS01

Flowchart summarizing the behavior of the developed algorithm:

![fluxograma](fluxograma.svg)

The "generateSchedule" function is the main one in the algorithm, receiving as a parameter an Agenda object, which contains the information needed for scheduling.
Inside is the recursive "processVivas" function, which takes as a parameter the list of vivas to be scheduled and a list of vivas already scheduled. This second list starts as empty.
First, the head of the list of vivas is obtained. The "recursiveCheckSchedule" function is called to obtain the first time period in which all the viva resources are available.
If a valid period has been found, the availability of the resources involved is adjusted accordingly. The process is then repeated with the tail of the viva list.
If there is no valid period for any of the vivas on the list, the process stops immediately.

```scala
  def generateSchedule(agenda: Agenda): Result[Schedule] =
    def processVivas(vivas: List[Viva], acc: List[Either[DomainError, VivaScheduled]]): (List[DomainError], List[VivaScheduled]) = vivas match
      case Nil => acc.partitionMap(identity)
      case viva :: remaining =>
        val resources = viva.roles.map(_.resource)
        val schedulePeriodResult = recursiveCheckSchedule(resources, agenda.duration, LocalDateTime.MIN, LocalDateTime.MAX, 0)
        val processedViva = schedulePeriodResult.map(schedulePeriod =>
          VivaScheduled(viva.title, viva.student, schedulePeriod.start, schedulePeriod.end, schedulePeriod.preference, viva.roles.map(role => RoleScheduled(role.resource.name, role.roleType)))
        )
        processedViva match
          // This is to stop immediately in case of an impossible schedule domain error
          case Left(_) => processVivas(List.empty[Viva], processedViva :: acc)
          case Right(proViva) => {
            val rem = adjustAvailabilities(remaining, resources, proViva)
            processVivas(rem, acc ++ List(processedViva))
          }

    val (errors, vivas) = processVivas(agenda.vivas.toList, Nil)
    errors.headOption.map(Left(_)).getOrElse(Right(Schedule(vivas)))
```

#### Get First Valid Schedule Period Algorithm

Defined by the "recursiveCheckSchedule" function, this algorithm aims to return a valid scheduling period in which all resources are available.

```scala
    def recursiveCheckSchedule(resources: Seq[Resource], duration: AgendaDuration,
                               possibleStart: LocalDateTime, possibleEnd: LocalDateTime, preference: Int): Result[SchedulePeriod] =
      if (resources.isEmpty)
      Right(SchedulePeriod(possibleStart, possibleStart.plus(duration.toDuration), preference))
    else
      resources.headOption.get.availability.map(availability => {
        // Is not impossible schedule
        if (!availability.start.toLocalDateTime.isAfter(possibleEnd) &&
          !availability.end.toLocalDateTime.isBefore(possibleStart)) {

          // Adjust the possible start and end to to the availability of the resource
          val maybeAPossibleStart = if (availability.start.toLocalDateTime.isAfter(possibleStart)) {
            availability.start.toLocalDateTime
          } else {
            possibleStart
          }
          val maybeAPossibleEnd = if (availability.end.toLocalDateTime.isBefore(possibleEnd)) {
            availability.end.toLocalDateTime
          } else {
            possibleEnd
          }

          val maybePossibleDuration = Duration.between(maybeAPossibleStart, maybeAPossibleEnd)

          //Checks if the duration of the viva fits in the new start and end times, and if so, checks schedule times with
          // the next resource
          if (maybePossibleDuration.compareTo(duration.toDuration) >= 0) {
            recursiveCheckSchedule(resources.drop(1), duration, maybeAPossibleStart, maybeAPossibleEnd, preference + availability.preference.toInt)
          } else {
            Left(ImpossibleSchedule)
          }
        } else {
          Left(ImpossibleSchedule)
        }
      }).find(_.isRight).getOrElse(Left(ImpossibleSchedule))
```

The recursive function starts with a list of resources, a fixed duration, possible start is LocalDate.MIN, possible end is LocalDate.MAX and preference to 0.
The first resource in the list is taken and a map is made of all its availability.
With the first availability in hand, it is tested whether it is within the current possible period of the recursion.
If it is valid, the possible start and possible end dates are trimmed. If the resulting interval is less than the duration of the viva, the schedule is impossible for that availability.
Otherwise, a new call is made to the recursive function, with the tail of the list of resources, fixed duration, new possible start and possible end intervals and the sum of the current availability preference.
In the end, the first schedule found that matches all the resources involved is returned.



#### Availability Adjustment Algorithm

This algorithm, using a start date, an end date and a list of availabilities, is able to make the necessary adjustments to discount the period from the list provided, resulting in a new list of availabilities for a given resource.

```scala
  def adjustAvailabilities(start: java.time.LocalDateTime, end: java.time.LocalDateTime, availabilities: Seq[Availability]): Seq[Availability] =
    removeEmptyPeriods(availabilities.flatMap { availability =>
      if (availability.start.toLocalDateTime.compareTo(start) <= 0 && availability.end.toLocalDateTime.compareTo(end) >= 0)
        List(
          Availability(availability.start, AvailabilityDate.from(start), availability.preference),
          Availability(AvailabilityDate.from(end), availability.end, availability.preference)
        )
      else if (availability.start.toLocalDateTime.compareTo(start) <= 0 && availability.end.toLocalDateTime.compareTo(start) >= 0 && availability.end.toLocalDateTime.compareTo(end) <= 0)
        List(
          Availability(availability.start, AvailabilityDate.from(start), availability.preference)
        )
      else if (availability.start.toLocalDateTime.compareTo(start) == 0 && availability.end.toLocalDateTime.compareTo(end) == 0)
        List()
      else if (availability.start.toLocalDateTime.compareTo(start) >= 0 && availability.start.toLocalDateTime.compareTo(end) <= 0 && availability.end.toLocalDateTime.compareTo(end) >= 0)
        List(
          Availability(AvailabilityDate.from(end), availability.end, availability.preference)
        )
      else
        List(availability)
    }).sortBy(_.start.toLocalDateTime)
```

This algorithm is prepared to deal with all cases.
In the event that the time interval is contained within an available availability interval, two new time intervals will be created, as in the following example:

**Interval to be discounted:** 10:30h - 11:00h

**Existing availability interval:** 09:30h - 12:00h (preference 5)

**Result** of the adjustment:

**Interval 1:** 09:30h - 10:30h (preference 5)

**Interval 2:** 11:00h - 12:00h (preference 5)

In the event that any of the times in the interval to be discounted corresponds to the start or end time of the availability, that availability will be replaced with an adjusted one.
In the event that the interval to be discounted corresponds exactly to the availability interval, that availability will be removed entirely.


### XMLWriter

To write the output file, we created the serialize method that orders vivas in a schedule by their start time, calculates the total preference, and constructs an XML <schedule> element containing serialized <viva> elements for each scheduled viva.

For each scheduled viva we created an XML <viva> element, including attributes such as student, title, start time, end time, and preference.
As well as the roles associated with a viva into XML elements, including president, advisor, co-advisors, and supervisors.

In case of an unexpected exception happens during the xml writing, the serialize method is  encapsulated with a Try:
```scala
val outputXML = Try(XMLWriter.serialize(sch)).fold(ex => Left(DomainError.XMLError(ex.getMessage)), Right(_))
```

### Unit Tests

Unit tests are a crucial part of our development process, ensuring the correctness of our code at a granular level. We have written unit tests for various components of our application, including domain models, XML reader and writer, and scheduling algorithm.

For domain models, we have tested the creation of each model and the associated validations. For example, we have tested the creation of `AvailabilityPreference` from a valid integer string (between 1 and 5) and checked for errors for invalid inputs.

For the XML reader, we have tested the reading of XML files and the creation of our domain models from the XML data. We have also tested the handling of errors when the XML data is not as expected.

For the XML writer, we have tested the serialization of our domain models into XML format. We have also tested the handling of errors when the domain models are not as expected.

For the scheduling algorithm, we have tested the generation of a schedule from an agenda. We have also tested the handling of errors when the agenda data is not as expected.

All our unit tests are written using the ScalaTest library. We have used the `AnyFlatSpec` style for our tests, which allows us to write tests in a "behavior-driven" style. This makes our tests easy to read and understand.

Here is an example of how we write our unit tests:

```scala
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import pj.domain.models.DomainError.*

class ResourceTypesTest extends AnyFlatSpec with Matchers:

  "ResourceName" should "create a valid ResourceName from a non-empty string" in :
  val result = ResourceName.from("test")
  result.isRight shouldBe true
  result.getOrElse("") shouldBe "test"

  it should "return an error for an empty string" in :
  val result = ResourceName.from("")
  result.isLeft shouldBe true
  result.left.getOrElse(SomethingWeirdHappenedError) shouldBe EmptyResourceName

```

In this example, we are testing the fuction `ResourceName.from(name: String)`. We have two tests for this function. The first test checks that the function returns the correct result for valid input. The second test checks that the function returns an error for invalid input.

### Functional Tests

Functional tests are a type of black-box testing that is based on the specifications of the software component under test. Functions are tested by feeding them input and examining the output. This type of testing is concerned with the results of the functions and not how the functions are implemented.

In our project, functional tests are used to validate the scheduling algorithm and the XML reader and writer. We use XML files as input for these tests. The XML reader reads the input file and creates the domain models. The scheduling algorithm then generates a schedule from these models. The XML writer writes this schedule to a XML Element. The XML Element is then compared with the expected XML output file.

In addition to the files provided by the teachers, we have included tests covering the following scenarios:
- Resource with empty name (e.g. " ")
- Resource with empty id (e.g. " ")
- Student with empty name (e.g. " ")
- Viva with empty title (e.g. " ")
- President without id
- Agenda without vivas node
- Viva with multiple advisors
- Viva with multiple presidents
- Viva with a role associated with a non-existent resource id
- Date with invalid format (e.g. "This is not a date...") 
- Duration with invalid format (e.g. "01:00:00-invalid-format")
- External resource with advisor role
- External resource with president role
- Teacher resource with supervisor role
- Availability end date before start date
- Preference as a non number string (e.g. "This is not a number")


## Milestone 2 – Property-based Tests

Property-based testing is a powerful technique for validating the correctness of software by specifying properties that a program should satisfy for all possible inputs. Unlike traditional example-based testing, where specific input-output pairs are tested, property-based testing involves defining high-level properties and generating a wide range of random test cases to ensure these properties hold. In Scala, the ScalaCheck library is widely used for this purpose, providing a framework for defining and testing properties with randomly generated data.

In the context of scheduling MSc dissertation defenses, property-based testing ensures that our scheduling algorithm behaves correctly across a diverse set of scenarios. This milestone focuses on implementing and validating various properties related to the scheduling of vivas (oral exams), ensuring that the generated schedules are valid and optimal according to defined criteria.

### Generators

The `Generators` object is a collection of methods used to generate random instances of various classes in the project.
These instances are used for property-based testing in Scala.
The object uses the `org.scalacheck.Gen` class to generate random instances.

In order to obtain a schedule generator that guarantees that schedules can be made in all cases, we have implemented the following logic:

1- The algorithm starts at `genValidAgenda`, where it first generates a duration for the vivas. It then generates the vivas with that duration `vivas <- genVivas(agendaDuration.toDuration)`

```scala
  def genValidAgenda: Gen[Agenda] =
    for
      agendaDuration <- genAgendaDuration
      vivas <- genVivas(agendaDuration.toDuration)
    yield Agenda(vivas, agendaDuration)
```

2- `genVivas` first generates a random number of vivas that will make up the agenda. It then generates a list of availabilities made up of sequential time periods. The number of availabilities is equal to the number of cheers, to ensure that all cheers can be scheduled.
Finally, roles are generated from the list of availabilities in order to share this list with all the resources involved. Finally, `num`` vivas are generated with `Gen.listOfN(num, genViva(roles, duration))`.

```scala
  def genVivas(duration: Duration): Gen[Seq[Viva]] =
    for
      num <- Gen.choose(minVivasPerAgenda, maxVivasPerAgenda)
      availabilities <- genAvailabilityList(num, LocalDateTime.now(), duration, false)
      roles <- genRoles(availabilities)
      vivas <- Gen.listOfN(num, genViva(roles, duration))
    yield vivas
```

3- The role generator is used to generate a vast number of roles that can be used in future vivas.

```scala
  def genRoles(avs: Seq[Availability]): Gen[Seq[Role]] =
    for
      numPres <- Gen.choose(1, maxPresidents)
      pres <- Gen.listOfN(numPres, genRole(Teacher, President, avs))
      numAdv <- Gen.choose(1, maxAdvisors)
      advisors <- Gen.listOfN(numAdv, genRole(Teacher, Advisor, avs))
      numCoAdvisors <- Gen.choose(0, maxCoAdvisors)
      coAdvisors <- Gen.listOfN(numCoAdvisors, genRole(gResourceType.sample.getOrElse(Teacher), CoAdvisor, avs))
      numSupervisors <- Gen.choose(0, maxSupervisors)
      supervisors <- Gen.listOfN(numSupervisors, genRole(External, Supervisor, avs))
      roles <- pres ++ advisors ++ coAdvisors ++ supervisors
    yield roles
```

4- In order to guarantee extra randomness, at the time of generating each viva, a sequential list of time periods at the beginning and end of the original list is added to each role's list of availabilities. The number of elements is randomized, ensuring that the original list of availabilities is present to ensure the validity of the schedule. The generation of roles ensures that the domain rules are complied with with regard to the number of presidents, advisors, co-advisors and supervisors that each viva should have, by selecting from the list of available `roles'.

```scala
  def genViva(roles: Seq[Role], duration: Duration): Gen[Viva] =
    val spvList = roles.filter(r => r.roleType == Supervisor)
    val coAdvList = roles.filter(r => r.roleType == CoAdvisor)
    val presList = roles.filter(r => r.roleType == President)
    val advList = roles.filter(r => r.roleType == Advisor)
    for
      vTitle <- genVivaTitle(numCharsTitle)
      student <- genStudent(numCharsStudent)
      pres <- Gen.oneOf(presList)
      adv <- Gen.oneOf(advList)
      coAdv <- Gen.someOf(coAdvList)
      spv <- Gen.someOf(spvList)
      roleList <- Gen.const(Seq(pres, adv) ++ coAdv ++ spv)
      newRoleList <- Gen.const(roleList.map(role => {
        // To add new availabilities at the end
        val newRole = role.resource.availability.lastOption.fold(role)(last => {
          roleNewAvList(last, role, duration)
        })
        // To add new availabilities at the start
        newRole.resource.availability.headOption.fold(role)(last => {
          roleNewAvListInverted(last, role, duration)
        })
      }))
    yield Viva(vTitle, student, newRoleList)
```

#### Here are some other important generators that we have implemented:


##### genResourceId(numCharacters: Int): Gen[ResourceId]


This method generates a random `ResourceId` with a specified number of alphanumeric characters.

##### genResourceName(numCharacters: Int): Gen[ResourceName]

This method generates a random `ResourceName` with a specified number of alphanumeric characters.

##### genVivaTitle(numCharacters: Int): Gen[VivaTitle]

This method generates a random `VivaTitle` with a specified number of alphanumeric characters.

##### genStudent(numCharacters: Int): Gen[Student]

This method generates a random `Student` with a specified number of alphanumeric characters.


##### genAgendaDuration: Gen[AgendaDuration]

This method generates a random `AgendaDuration`.


##### genResource(resourceType: ResourceType, avs: Seq[Availability]): Gen[Resource]

This method generates a random `Resource` with a specified `ResourceType` and an `Availability` string.

##### gRoleType: Gen[RoleType]

This method generates a random `RoleType`.

##### gResourceType: Gen[ResourceType]

This method generates a random `ResourceType` between Teacher and External.

##### genAvailabilityPreference(): Gen[AvailabilityPreference]

This method generates a random `AvailabilityPreference`.


### Properties

#### Property: All viva must be scheduled in the time intervals in which its resources are available

This property takes as input a generator from a schedule that produces a valid schedule with the MS1 algorithm.
Two versions of this property have been made, one just checks within the availability list of each resource
if it has availability for the time defined in a given VivaSchedule and the other takes into account the
takes into account the adjustment of resource availability as the vivas are iterated in the validation.

**1st version - Without availability adjustment**

First, the schedule is generated from the agenda using the algorithm developed.

```scala 
  property(
  "all viva must be scheduled in the time intervals in which its resources are available"
) = forAll(validAgenda) { agenda => {
  val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

 ...
```

All the vivas present in this schedule are iterated over and for each one the list of availabilities is obtained
of each resource present in the schedule object (Seq[Seq[Availability]]).

```scala 
 ...
        val avList = agenda.vivas.find(_.student == o.student)
  .map(viva => viva.roles.map(role => role.resource.availability))
  .getOrElse(Seq.empty)vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

 ...
```

Each element of this list is iterated and finally it is checked to see if there is at least one availability that matches
with the availability scheduled in the respective viva.
```scala 
          ...

          avList.forall(resourceAvList => {
            resourceAvList.exists(av => av.start.toLocalDateTime.compareTo(o.start) <= 0 &&
              av.end.toLocalDateTime.compareTo(o.end) >= 0)
          }
            
          ...
```

**2nd version - With availability adjustment**

This version, despite having a similar concept to the first, adjusts the availability during iteration.
This adjustment is possible using a recursive function where we can vary the list of
resources in an immutable way.
During the iteration, if any viva schedule does not meet the requirement,
the failure is alerted immediately as follows:
```scala
...
              val success = avList.forall(resourceAvList => {
                resourceAvList.exists(av => av.start.toLocalDateTime.compareTo(o.start) <= 0 &&
                  av.end.toLocalDateTime.compareTo(o.end) >= 0)
              })
              if (!success) {
                recursiveValidation(List.empty, List.empty, true)
              }
```

If there is no availability, the recursion stops using the empty list of vivas in the first parameter and the “failed” variable
to “true” in the last parameter.

When the list in the first parameter is empty and the “failed” parameter is “true”,
the property fails:

```scala
...
        case Nil =>
          if (failed) false else true
...
```

The availability is adjusted in every iteration:
```scala
...
              val rem = ScheduleAlgorithm1.adjustAvailabilities(remaining, resources, o.start, o.end)
              recursiveValidation(rem, filteredList, false)
...
```

We consider this alternative to be the most correct and the one with the most accurate validation.


#### Property: One resource cannot be overlapped in two scheduled viva

For this test, from the list of scheduled vivas we first obtain
a list with all the resources present in the schedule (without repeated elements).
Next, this list is iterated, and for each resource, a list of vivas is obtained in which that
resource is involved.
Once we have the list of viva events for that resource, we obtain a list of 2 by 2 combinations from that list.

```scala
...
        val vivasForThatResource = vs.vivas.filter(v => v.roles.exists(role => role.name == resource))
        if (vivasForThatResource.sizeIs == 1) {
          true
        } else {
          val combinations = vivasForThatResource.combinations(2).map(_.toList).toList
...
```

For example, the following list :

List(1,2,3) 

Becomes :

List(List(1,2), List(2,3), List(1,3))

From the list of all possible combinations of the vivas in which the resource is involved, finally
it checks that the vivas of each combination do not intersect temporally. If they do, the test fails,
i.e. the resource is overlapping in two viva schedules.



```scala
...
combinations.forall(comb => {

  comb match
  case first :: second :: _ =>
  val period1Start = first.start
  val period1End = first.end

  val period2Start = second.start
  val period2End = second.end

  val intersect =
    period1Start.isBefore(period2End) &&
      period2Start.isBefore(period1End)

  !intersect
  case _ => false

})
...
```

#### Property: The total preference of the scheduled vivas must always equal the sum of the preferences of the individual vivas

The purpose of this test is to validate whether the “totalPreference” attribute, stored in the output file, is equivalent to the sum of the
of the preferences of all the vivas scheduled. First, the schedule is made from a valid agenda.
Then, using the “fromAttribute” function, the “totalPreference” of the schedule is obtained.
Finally, all the vivas scheduled are iterated with a “map” and the sum of the preferences is obtained.
If this sum is equal to “totalPreference”, the test passes.

```scala
  property(
    "The total preference of the scheduled vivas must always equal the sum of the preferences of the individual vivas"
  ) = forAll(validAgenda) { agenda => {
    val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

    vivasSchedule.fold(_ => false, vs => {

      Try(XMLWriter.serialize(vs)).fold(ex => false, vivasScheduleXml => {
        val totalPreference = fromAttribute(vivasScheduleXml, "totalPreference")

        val sumOfPreferences = vs.vivas.map(_.preference).sum

        totalPreference.fold(_ => false, n => n == sumOfPreferences.toString)
      })

    })
  }

  }
```


#### Property: The total number of scheduled vivas must be equal to the total number of vivas in the agenda

The purpose of this simple test is to validate that the size of the list of Viva users available for scheduling is the same when scheduling takes place.

```scala
  property(
  "The total number of scheduled vivas must be equal to the total number of vivas in the agenda"
) = forAll(validAgenda) { agenda => {
  val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)

  vivasSchedule.fold(_ => false, vs => {
    vs.vivas.sizeIs == agenda.vivas.size
  })
}
}
```

#### Property: The resources of the agenda must have the same roles in the scheduled agenda

This property tests whether the resource functions in the scheduled agenda are the same as those in the original agenda.
It generates a schedule for the agenda and then compares the roles of the resources in the scheduled vivas with those in the original agenda. The property passes if all the resources in the scheduled vivas have the same roles as in the original schedule.
```scala
property(
  "The resources of the agenda must have the same roles in the scheduled agenda"
) = forAll(validAgenda) { agenda => {
  val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)
  vivasSchedule.fold(_ => false, vs => {
    val resources = vs.vivas.flatMap(viva => viva.roles.map(role => (role.name, role.roleType))).distinct
    resources.forall(resource => {
      agenda.vivas.flatMap(viva => viva.roles.map(role => (role.resource.name, role.roleType)))
        .filter(obj => obj == resource).sizeIs > 0
    })
  })
}
}
```

#### Property: The schedule vivas must have the end time after the start time

This property tests whether the end time of each scheduled viva session is later than its start time. It generates an agenda for the agenda and then checks the start and end times of each scheduled viva session. Ownership is approved if the end time of each scheduled continuous training session is later than its start time.

```scala
property(
  "The schedule vivas must have the end time after the start time"
) = forAll(validAgenda) { agenda => {
  val vivasSchedule = ScheduleAlgorithm1.generateSchedule(agenda)
  vivasSchedule.fold(_ => false, vs => {
    vs.vivas.forall(vivaSchedule => {
      vivaSchedule.end.isAfter(vivaSchedule.start)
    }
    )
  })
}
}
```


## Milestone 3 – Preference Maximization

Milestone 3 of our project focuses on enhancing the scheduling process for MSc dissertation defenses by incorporating preference maximization. The primary objective is to develop a scheduling solution that not only meets all the required constraints but also maximizes the overall satisfaction of the participants involved. This involves assigning higher preferences to time slots that are more favorable for the participants, thus improving the quality and acceptance of the final schedule.

Building upon the foundational work from previous milestones, this phase integrates advanced techniques to evaluate and select the best possible scheduling options. By carefully considering the preferences of all involved resources, we aim to achieve a schedule that balances efficiency with participant satisfaction, ensuring that the scheduling process is both effective and agreeable to all parties.


### Analysis

When considering the implementation of scheduling algorithms, the selection of both brute force and greedy algorithms can be justified through a detailed analysis of their respective strengths and applications.

**Brute Force Algorithm Analysis:**

The brute force algorithm is a fundamental approach that systematically explores all possible solutions to a given problem, ensuring that the optimal solution is identified. This method serves as an essential benchmark for evaluating the performance of more sophisticated heuristic and metaheuristic algorithms. Its primary advantage lies in its ability to guarantee the discovery of the best possible solution by exhaustively considering every possible configuration. This makes it particularly valuable in scenarios where absolute accuracy is paramount, and the problem size is manageable.

However, the brute force approach comes with significant limitations. It is computationally expensive and becomes impractical for large-scale problems due to the exponential growth in the number of possible solutions with increasing problem size. Despite this, its role in providing a baseline for comparison cannot be understated. By implementing the brute force algorithm, one can obtain a clear reference point against which the efficiency and effectiveness of other algorithms can be measured. This is particularly useful during initial feasibility studies and for validating the performance of more complex algorithms.

**Greedy Algorithm Analysis:**

In contrast, the greedy algorithm adopts a heuristic-based approach, making a series of locally optimal choices with the hope of finding a global optimum. This method is particularly advantageous in scheduling scenarios where rapid decision-making is crucial. The simplicity and efficiency of the greedy algorithm make it a practical choice for situations that require quick, real-time solutions. It is especially useful in environments where the problem size or complexity precludes the feasibility of exhaustive search methods like brute force.

While the greedy algorithm offers speed and ease of implementation, it does come with its own set of trade-offs. The main limitation is that it does not always guarantee an optimal solution, particularly in complex or highly constrained environments. The nature of making locally optimal choices can sometimes lead to suboptimal global outcomes. Despite this, the greedy algorithm's ability to provide good enough solutions in a fraction of the time required by exhaustive methods makes it a valuable tool in the scheduler's toolkit.

**Conclusion:**

When considering alternatives to brute force and greedy algorithms for scheduling, Constraint Satisfaction Problems (CSP) and Genetic Algorithms offer distinct advantages. CSPs solve problems by enforcing strict constraints using techniques like backtracking and constraint propagation, making them suitable for scenarios with well-defined requirements. However, they can be computationally expensive for large problem spaces. Genetic Algorithms, inspired by natural selection, evolve candidate solutions through selection, crossover, and mutation. They are effective for complex optimization problems, capable of exploring large search spaces, but require careful parameter tuning and significant computational resources. These methods provide robust options for tackling various scheduling challenges.

In conclusion, the decision to implement both brute force and greedy algorithms is driven by a desire to balance thoroughness and practicality. The brute force algorithm provides a comprehensive benchmark, ensuring that all possible solutions are considered and the optimal one identified, albeit at a high computational cost. Meanwhile, the greedy algorithm offers a swift, heuristic-based approach that can yield satisfactory solutions quickly, making it suitable for real-time scheduling needs. This dual implementation strategy allows for robust performance evaluation and practical application across a range of scheduling scenarios, leveraging the strengths of each algorithm to address different aspects of the problem space.


### Approach Taken

To tackle the problem of preference maximization, we employed two different algorithmic approaches:

**Greedy Algorithm:** This approach prioritizes local optimization by making the best possible choice at each step. The greedy algorithm iteratively selects the most favorable time slots based on the given preferences, aiming to build a solution that is near-optimal in terms of overall satisfaction.

**Brute Force Algorithm:** The brute force approach exhaustively evaluates all possible combinations of time slots to guarantee the optimal schedule. By considering every potential arrangement, this algorithm ensures that the final schedule is the best possible one according to the preference criteria, though it comes at a higher computational cost.

Both approaches were implemented in Scala and rigorously tested to ensure their correctness and efficiency. Through this comparative analysis, we aimed to determine the most effective method for achieving the highest overall preference in the scheduling of dissertation defenses.

#### Implementation

The following topics will describe the technical details of the two algorithms implemented in the Scala project.

##### Greedy Algorithm

In the previous FCFS implementation, the `recursiveCheckSchedule` function returned the first possible `SchedulePeriod` based on the inputs provided, as can be confirmed with the following code snippet.

```scala
... }).find(_.isRight).getOrElse(Left(ImpossibleSchedule))
```

The `find` finds the first `Right` element in the result list, and if it doesn't exist, `Left(ImpossibleSchedule)` is returned. In this way we guarantee a First-Come First-Served computation, because we guarantee that the first result obtained is used.

In the case of implementing the Greedy Algorithm, instead of taking the first possible solution, we made a small adaptation to look for the result with the best preference. This way, each iteration will always choose the one with the best preference from the list of possible results, as can be seen in the following code snippet.

```scala
   ...  }).foldLeft[Result[SchedulePeriod]](Left(ImpossibleSchedule)):
        case (acc, Right(currentSchedule)) => acc match
          case Left(_) => Right(currentSchedule)
          case Right(bestSchedule) => if (currentSchedule.preference > bestSchedule.preference) Right(currentSchedule) else acc
        case (acc, Left(_)) => acc
```

Naturally, this approach does not produce the most correct results and is not guaranteed to maximize preferences when looking at the overall scope of the result. In a given iteration, sometimes not choosing the result with the best preference results in higher preferences in the next iterations and vice versa. In order to obtain absolute maximization, we implemented a Brute Force algorithm which will be analysed in the following topic.


##### Brute Force Algorithm

In order to implement the Brute Force algorithm, we used the code already developed for FCFS with just a few modifications.

The `recursiveCheckSchedule` function developed for FCFS returned the first valid `Result[SchedulePeriod]` found (FCFS), but for Brute Force the approach was to return a list of all possible scheduling periods `List[Result[SchedulePeriod]]`. In this way, using recursion and backtracking again, in the next iterations the first element of the list will be chosen, then the second element and so on until we end up with a `List[(List[DomainError], List[VivaScheduled])]` in the `processVivas` function. This list represents all the scheduling possibilities given the inputs provided (Vivas, availabilities, resources, duration, etc).

In the end, this list is iterated in order to find the `List[VivaScheduled]` with the highest sum of preferences (totalPreference). In this way, we obtain the desired maximization of preferences.



### Study of algorithm complexity

#### Brute Force Algorithm

1. **`generateSchedule` function:**
    - This function processes all possible schedules and filters out those with errors. It then finds the schedule with the highest preference sum.
    - **Time Complexity:** This depends on the `processVivas` function and subsequent filtering and folding operations.

2. **`processVivas` function:**
    - This function recursively processes each viva and checks scheduling periods.
    - Let \( n \) be the number of vivas, and \( r \) be the average number of resources per viva.
    - The recursion explores all possible combinations of scheduling periods for all vivas.

3. **`recursiveCheckSchedule` function:**
    - This function checks all possible scheduling periods for a set of resources within the given duration.
    - In the worst case, each resource's availability might be checked against all other resources' availability.
    - **Time Complexity:** ![BruteForceComplexity.svg](files/BruteForceComplexity.svg), where \( a \) is the average number of availability slots per resource, \( r \) is the number of resources, and \( n \) is the number of vivas. This represents the exponential nature of checking all possible schedules.

**Overall Complexity of Brute Force:**
- The overall complexity is dominated by the recursive exploration of all scheduling possibilities.
- **Time Complexity:** ![BruteForceComplexity.svg](files/BruteForceComplexity.svg)

#### Greedy Algorithm

1. **`generateSchedule` function:**
    - This function processes vivas and stops immediately if an impossible schedule is detected.
    - **Time Complexity:** This depends on the `processVivas` function.

2. **`processVivas` function:**
    - This function processes each viva in sequence and checks for the earliest valid scheduling period.
    - **Time Complexity:** The function is called recursively for each viva, leading to a linear pass over all vivas.

3. **`recursiveCheckSchedule` function:**
    - This function checks scheduling periods for a set of resources within the given duration.
    - It stops at the first valid scheduling period with the highest preference.
    - **Time Complexity:** In the worst case, each resource's availability might be checked sequentially.

**Overall Complexity of Greedy:**
- The greedy approach processes each viva in a linear fashion, checking the earliest valid scheduling period.
- **Time Complexity:** ![GreedyComplexity.svg](files/GreedyComplexity.svg), where \( n \) is the number of vivas, \( r \) is the number of resources, and \( a \) is the average number of availability slots per resource.

#### Comparison

- **Brute Force Algorithm:** ![BruteForceComplexity.svg](files/BruteForceComplexity.svg)
    - The complexity is exponential due to exploring all possible combinations of scheduling periods for all vivas.
- **Greedy Algorithm:** ![GreedyComplexity.svg](files/GreedyComplexity.svg)
    - The complexity is linear in terms of the number of vivas, the number of resources, and their availability slots.

The brute force algorithm is much more computationally expensive compared to the greedy algorithm. While the brute force method guarantees finding the optimal schedule, its practicality is limited due to its exponential time complexity. The greedy algorithm, while faster and more practical, does not guarantee the optimal solution but provides a feasible schedule in a much shorter time.



### Results - Comparison of approaches
These are the results that have been accomplished during this milestone 3 algorithms, where the values are in the format Preference (Time) and the NA means that no solution was found:

|              File              |        FCFS       |        Brute       |       Greedy       |
|--------------------------------|-------------------|--------------------|--------------------|
|         valid_agenda_01_in.xml |   NA (0.199000 s) |   104 (0.402000 s) |    101 (0.014000 s) |
|         valid_agenda_02_in.xml |  121 (0.121000 s) |   129 (0.006000 s) |    129 (0.003000 s) |
|         valid_agenda_03_in.xml |   84 (0.038000 s) |    84 (0.004000 s) |     84 (0.002000 s) |
|        valid_agenda_04b_in.xml |   98 (0.025000 s) |    98 (0.004000 s) |     98 (0.003000 s) |
|         valid_agenda_04_in.xml |   NA (0.021000 s) |    NA (0.003000 s) |     NA (0.002000 s) |
|         valid_agenda_05_in.xml |  141 (0.022000 s) |   141 (0.004000 s) |    141 (0.002000 s) |
|         valid_agenda_06_in.xml |   78 (0.025000 s) |    78 (0.005000 s) |     78 (0.003000 s) |
|         valid_agenda_07_in.xml |   NA (0.014000 s) |   106 (0.005000 s) |     NA (0.002000 s) |
|         valid_agenda_08_in.xml |  136 (0.019000 s) |   136 (0.007000 s) |    136 (0.003000 s) |
|         valid_agenda_09_in.xml |   NA (0.014000 s) |    86 (0.004000 s) |     NA (0.002000 s) |
|         valid_agenda_10_in.xml |   NA (0.018000 s) |   149 (0.009000 s) |     NA (0.003000 s) |
|         valid_agenda_11_in.xml |  174 (0.016000 s) |   174 (0.006000 s) |    174 (0.004000 s) |
|         valid_agenda_12_in.xml |  202 (0.017000 s) |   202 (0.007000 s) |    202 (0.003000 s) |
|         valid_agenda_13_in.xml |  156 (0.012000 s) |   156 (0.005000 s) |    156 (0.003000 s) |
|         valid_agenda_14_in.xml |   NA (0.007000 s) |    83 (307.782000 s) |     NA (0.003000 s) |
|         valid_agenda_15_in.xml |   99 (0.009000 s) |    99 (0.003000 s) |     99 (0.003000 s) |
|         valid_agenda_16_in.xml |  118 (0.011000 s) |   118 (0.003000 s) |    118 (0.002000 s) |
|         valid_agenda_17_in.xml |   NA (0.007000 s) |    71 (0.004000 s) |     NA (0.003000 s) |
|         valid_agenda_18_in.xml |   82 (0.011000 s) |    82 (0.004000 s) |     82 (0.003000 s) |
|        valid_agenda_19b_in.xml |  103 (0.010000 s) |   109 (0.003000 s) |    109 (0.003000 s) |
|         valid_agenda_19_in.xml |   NA (0.009000 s) |    NA (0.003000 s) |     NA (0.002000 s) |
|         valid_agenda_20_in.xml |  129 (0.013000 s) |   129 (0.004000 s) |    129 (0.003000 s) |
|         valid_agenda_21_in.xml |   NA (0.021000 s) |   272 (0.006000 s) |     NA (0.005000 s) |
|         valid_agenda_22_in.xml |  266 (0.015000 s) |   266 (0.005000 s) |    266 (0.004000 s) |
|         valid_agenda_23_in.xml |   NA (0.011000 s) |   245 (0.574000 s) |     NA (0.004000 s) |
|        valid_agenda_24b_in.xml |   NA (0.012000 s) |   219 (0.004000 s) |    219 (0.005000 s) |
|         valid_agenda_24_in.xml |   NA (0.013000 s) |    NA (0.004000 s) |     NA (0.005000 s) |
|         valid_agenda_25_in.xml |   NA (0.015000 s) |   237 (0.006000 s) |     NA (0.006000 s) |
|         valid_agenda_26_in.xml |  281 (0.013000 s) |   281 (0.004000 s) |    281 (0.005000 s) |
|         valid_agenda_27_in.xml |  156 (0.013000 s) |   156 (0.003000 s) |    156 (0.004000 s) |
|        valid_agenda_28b_in.xml |  286 (0.018000 s) |   286 (0.005000 s) |    286 (0.006000 s) |
|         valid_agenda_28_in.xml |   NA (0.014000 s) |    NA (0.004000 s) |     NA (0.005000 s) |
|         valid_agenda_29_in.xml |  163 (0.012000 s) |   163 (0.002000 s) |    163 (0.004000 s) |
|         valid_agenda_30_in.xml |  268 (0.013000 s) |   268 (0.004000 s) |    268 (0.004000 s) |
|         valid_agenda_31_in.xml |  108 (0.012000 s) |   126 (0.025000 s) |    126 (0.003000 s) |
|         valid_agenda_32_in.xml |  199 (0.015000 s) |   203 (0.004000 s) |    203 (0.004000 s) |
|        valid_agenda_33b_in.xml |   NA (0.016000 s) |   265 (0.013000 s) |     NA (0.005000 s) |
|         valid_agenda_33_in.xml |   NA (0.013000 s) |    NA (0.014000 s) |     NA (0.005000 s) |
|         valid_agenda_34_in.xml |   NA (0.010000 s) |    NA (1.659000 s) |     NA (0.004000 s) |
|         valid_agenda_35_in.xml |   NA (0.011000 s) |   237 (0.006000 s) |    237 (0.004000 s) |
|        valid_agenda_36b_in.xml |  277 (0.017000 s) |   334 (325.167000 s) |     NA (0.004000 s) |
|         valid_agenda_36_in.xml |   NA (0.013000 s) |    NA (0.220000 s) |     NA (0.004000 s) |
|         valid_agenda_37_in.xml |   NA (0.008000 s) |   214 (19.723000 s) |     NA (0.003000 s) |
|        valid_agenda_38b_in.xml |  242 (0.012000 s) |   242 (0.004000 s) |     NA (0.003000 s) |
|         valid_agenda_38_in.xml |   NA (0.010000 s) |    NA (0.003000 s) |     NA (0.003000 s) |
|         valid_agenda_39_in.xml |   NA (0.006000 s) |   133 (0.004000 s) |     NA (0.003000 s) |
|         valid_agenda_40_in.xml |  196 (0.011000 s) |   196 (0.003000 s) |    196 (0.003000 s) |

#### Comparison of Algorithms:
##### FCFS (First-Come, First-Served):
- Provides results quickly (low execution time).
- Occasionally returns "NA" (no solution found) for certain inputs where Brute Force finds a solution.
- Example: valid_agenda_01_in.xml results in "NA", whereas Brute Force finds a solution in 0.402 seconds.

##### Brute Force:
- Provides results for most cases where solutions exist.
- Higher execution times compared to FCFS and Greedy due to exhaustive search.
- Example: valid_agenda_14_in.xml takes 307.782 seconds to find a solution.

##### Greedy:
- Provides solutions quickly in many cases.
- Occasionally returns "NA" similar to FCFS for certain inputs where Brute Force finds a solution.
- Example: valid_agenda_07_in.xml results in "NA", while Brute Force finds a solution in 0.005 seconds.
#### Summary:
##### Performance:

- **FCFS**: Fast execution time, simple approach, but not always optimal.
- **Brute Force**: Guarantees optimal solutions but with higher computational cost.
- **Greedy**: Fast execution, potentially suboptimal solutions depending on the problem.

##### Solution Availability:

- FCFS and Greedy sometimes return "NA" where Brute Force finds a solution, indicating limitations in navigating complex problem spaces.
##### Conclusions:

- Choose FCFS for simplicity and quick execution where optimality is less critical.
- Use Brute Force when exact optimal solutions are necessary, albeit at the cost of longer computation times.
- Greedy can be a good compromise for speed and reasonable solutions but may require careful consideration of problem constraints to avoid suboptimal outcomes.

### Functional Tests 

Functional tests are a critical part of the development process, ensuring that our scheduling algorithms work correctly.
These tests involve running our algorithms with some input data and comparing the generated schedules with the expected output.

Our functional tests are located under the `files/assessment/ms03/functionalTests/` directory.
This directory contains separate subdirectories for each of our scheduling algorithms: `bruteForce`, `fcfs`, and `greedy`.
Each of these subdirectories contains pairs of input and output XML files that represent test cases for the corresponding algorithm.

Each input file represents an agenda of vivas to be scheduled, and each output file represents the expected schedule generated by the algorithm.
Our algorithms read the input files, generate a schedule, and then compare the generated schedule with the expected output.
This allows us to verify that our algorithms are producing the correct schedules.

We have also conducted a detailed analysis of our algorithms performance using various test cases.
The image below illustrates the results of our tests for files 3 and 4 across all three algorithms:

![functional tests result](files/assessment/ms03/functionalTests/img.png)
_Note 1_: The vivas on the file 3 and 4 are the same, but in a different order.

_Note 2_: The numbers inside each cell represent the sum of the preferences of all the resources of that viva, in that specific time slot.

_Note 3_: The Viva 1 and Viva 2 share one common resource, that's why the schedules can't overlap.

_Note 4_: The viva's duration is 1 hour.

As shown in the image, our algorithms return different results based on which algorithm is being used.
The Brute Force algorithm produces the best results in terms of preference maximization.
The Greedy algorithm, while faster, does not always produce the best results.
The FCFS algorithm, while simple, does not consider preferences and thus does not maximize satisfaction.

### Unit Tests 

Unit tests play a crucial role in our development process, ensuring the correctness of our code at a granular level.
For Milestone 3, since we already had unit tests for our domain models, XML reader and writer, and FCFS algorithm, we only needed to develop unitary tests for the new functionality introduced in this milestone, namely the Greedy and Brute Force algorithms.

The unit tests for the greedy and brute force scheduling algorithms ensure that they correctly maximize the overall preference.

All our unit tests are written using the ScalaTest library.
We have used the `AnyFlatSpec` style for our tests, which allows us to write tests in a "behavior-driven" style.
This makes our tests easy to read and understand.

Here is an example of how we write our unit tests:

```scala
"recursiveCheckSchedule" should "return schedule period when resources are available" in:
    // ...
    result should contain only Right(SchedulePeriod(initialDate, initialDate.plusHours(1), 1))

  it should "return empty list when resources are not available" in:
    // ...
    result should be(empty)
```

### Improvements for the future

A number of enhancements can be investigated to improve the implemented brute force and greedy algorithms. Balanced and more efficient solutions can be produced by creating hybrid algorithms that combine the heuristic efficiency of greedy methods with the exhaustive search capabilities of brute force techniques. In a hybrid method, for example, a greedy algorithm could be used to quickly produce an initial result that is refined by more thorough search approaches.

Incorporating advanced constraints, such as filtering out useless resource allocations early in the process, for example resources that are not shared across the given vivas, can significantly reduce computational complexity. This can make both greedy and brute force methods more efficient by narrowing the search space.

Furthermore, scheduling efficiency can be greatly increased by optimizing the greedy method to prioritize choosing viva sessions based on the greatest preference of resources. The algorithm makes sure that vital resources are used as efficiently as possible by giving resources with higher priority levels more attention than others throughout the allocation process. By intelligently assigning resources based on their availability and importance, this adjustment improves overall scheduling performance and leads to more successful scheduling results.

Load testing could be used for evaluating the performance and scalability of scheduling algorithms. By subjecting algorithms to varying levels of simulated workload, load tests simulate real-world conditions to assess how well the algorithms handle different volumes of scheduling tasks and resource demands. This process helps identify potential bottlenecks, performance limitations, and areas for optimization.

These enhancements can greatly increase the efficacy and efficiency of scheduling algorithms, resulting in more optimal scheduling solutions and better resource use. To assess how effectively these improved algorithms function under varied workloads and scenarios, comprehensive load testing is necessary. It makes it possible to spot possible bottlenecks, fix them, improve speed, and guarantee resilience in practical applications.


# Conclusion

This report documents the development of an application to schedule MSc dissertation defenses using functional programming techniques in Scala. By leveraging immutable data structures and pure functions, the project aims to create a reliable and maintainable solution to the NP-hard scheduling problem, progressively refining the approach across multiple milestones. The state-of-the-art review highlights the relevance of various scheduling algorithms and the advantages of functional programming, providing a solid foundation for the solution design and implementation.