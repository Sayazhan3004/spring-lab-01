\# Laboratory Work 12



\## Automated Testing



Student: Tileukozha Sayazhan  

Group: 2410 IS  

Register position: 15  

Variant: 4  

Branch: lab12  



\## Task 1: Unit Testing



ReviewService was tested using JUnit 5, Mockito and AssertJ.



Implemented tests:

\- returnsExistingReview

\- missingReviewThrowsException

\- savesCorrectReviewUsingArgumentCaptor

\- rejectsSecondReviewBySameReader

\- rejectsBlankComment



Result:

\- Tests run: 4

\- Failures: 0

\- Errors: 0

\- Skipped: 0



\## Task 2: Web Slice Testing



@WebMvcTest, MockMvc and @MockitoBean were used.



Verified HTTP statuses:

\- 200 OK for existing review

\- 404 Not Found for missing review

\- 400 Bad Request for invalid request body



Security was preserved using:

\- @WithMockUser

\- csrf()



Result:

\- Tests run: 3

\- Failures: 0

\- Errors: 0

\- Skipped: 0



\## Task 3: Data Slice Testing



@DataJpaTest and TestEntityManager were used.



Variant-specific sorting requirement was implemented:

\- reviews for one book are returned in descending order by rating



Sorting test result:

\- ratings order: \[5, 4, 3]



Additional repository test:

\- reviews of other books are excluded



Result:

\- Tests run: 2

\- Failures: 0

\- Errors: 0

\- Skipped: 0



\## Task 4: Integration Testing



A PostgreSQL Testcontainers integration test was implemented.



Test class:

\- ReviewApiIntegrationTest



Docker environment status:

\- Docker was not available on the current computer.



Actual message:

\- Could not find a valid Docker environment.

\- As no valid configuration was found, execution cannot continue.



Because of this, the integration test was skipped automatically.



Result:

\- Tests run: 1

\- Failures: 0

\- Errors: 0

\- Skipped: 1



\## Task 5: JaCoCo Coverage



Package analyzed:

\- kz.iitu.springlab.review



Before additional test:

\- Instruction coverage: 79%

\- Branch coverage: 75%

\- Missed lines: 11 of 47



After additional test:

\- Instruction coverage: 82%

\- Branch coverage: 100%

\- Missed lines: 10 of 47



Additional test added:

\- rejectsBlankComment



Explanation:

The additional test executed the previously uncovered branch in:

if (comment.isBlank())



After adding the test, this branch became fully covered.



\## Task 6: Build Result



Command:

\- .\\mvnw.cmd clean verify



Final result:

\- Tests run: 27

\- Failures: 0

\- Errors: 0

\- Skipped: 1

\- BUILD SUCCESS



\## Conclusion



In this laboratory work, unit, web slice, data slice and integration-style automated tests were prepared for the Review module.  

The project was successfully verified with Maven and JaCoCo.  

The additional JaCoCo improvement task was completed successfully by increasing Review package branch coverage from 75% to 100%.

