
package yora_backend;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CodingQuestionDataLoader implements CommandLineRunner {

    private final CodingQuestionRepository repository;

    public CodingQuestionDataLoader(CodingQuestionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        if (repository.count() > 0) {
            return;
        }

        addQuestion(
            "Find the Largest Number",
            "Find the largest number in an integer array.",
            "Beginner",
            "5\n10 25 8 40 15",
            "40",
            "1. Read the array size.\n2. Read array elements.\n3. Find the largest element.\n4. Print the answer."
        );

        addQuestion(
            "Find the Second Largest Number",
            "Find the second largest distinct number in an array.",
            "Beginner",
            "5\n10 25 8 40 15",
            "25",
            "1. Read the array size.\n2. Read array elements.\n3. Find the second largest distinct number.\n4. Print the answer."
        );

        addQuestion(
            "Reverse an Array",
            "Print the elements of an array in reverse order.",
            "Beginner",
            "5\n1 2 3 4 5",
            "5 4 3 2 1",
            "1. Read the array size.\n2. Read array elements.\n3. Print them in reverse order."
        );

        addQuestion(
            "Two Sum",
            "Find the indices of two elements whose sum equals the target.",
            "Intermediate",
            "4\n2 7 11 15\n9",
            "0 1",
            "1. Read the array size.\n2. Read array elements.\n3. Read the target.\n4. Print the two indices."
        );

        addQuestion(
            "Binary Search",
            "Find the target element in a sorted array using binary search.",
            "Intermediate",
            "5\n1 3 5 7 9\n7",
            "3",
            "1. Read the sorted array.\n2. Read the target.\n3. Apply binary search.\n4. Print its index, or -1 if not found."
        );

        addQuestion(
            "Maximum Subarray Sum",
            "Find the maximum sum of a contiguous subarray.",
            "Advanced",
            "5\n-2 1 -3 4  -1",
            "4",
            "1. Read the array.\n2. Find the maximum contiguous subarray sum.\n3. Print the result."
        );
    }

    private void addQuestion(
            String title,
            String description,
            String difficulty,
            String exampleInput,
            String expectedOutput,
            String instructions) {

        CodingQuestion question = new CodingQuestion();

        question.setTitle(title);
        question.setDescription(description);
        question.setDifficulty(difficulty);
        question.setExampleInput(exampleInput);
        question.setExpectedOutput(expectedOutput);
        question.setInstructions(instructions);

        repository.save(question);
    }
}
