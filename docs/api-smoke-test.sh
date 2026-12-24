#!/usr/bin/env bash
# Checks every endpoint of a running backend. Needs bash and curl (on Windows use Git Bash).
#
#   bash docs/api-smoke-test.sh                        # http://localhost:8080
#   bash docs/api-smoke-test.sh http://localhost:3000  # through the frontend proxy
#
# Use it with the "standalone" profile. It adds two results for associate 101, and one
# assessment that it cannot delete, because the API has no endpoint for that.
set -u
API="${1:-http://localhost:8080}/api/v1"
passed=0; failed=0; body=""

if ! curl -s -o /dev/null "$API/assessments"; then
  echo "No answer from $API. Start the backend first."; exit 1
fi

# check <description> <expected status> <text the body must contain, or ""> <curl arguments...>
check() {
  local name="$1" expected="$2" text="$3"; shift 3
  local response status
  response=$(curl -s -w $'\n%{http_code}' -H 'Content-Type: application/json' "$@")
  status="${response##*$'\n'}"; body="${response%$'\n'*}"
  if [ "$status" = "$expected" ] && [[ "$body" == *"$text"* ]]; then
    passed=$((passed + 1)); echo "ok    $name"
  else
    failed=$((failed + 1)); echo "FAIL  $name (expected $expected, got $status): $body"
  fi
}
# field <name>: first number stored under that name in the last body
field() { grep -o "\"$1\":[0-9]*" <<< "$body" | head -1 | cut -d: -f2; }

# Core Java, questions 1-16. These answers give OOP 6/6, Collections 3/8, Exceptions 3/8, Threads 5/8.
MIXED='{"associateId":101,"answers":[
 {"questionId":1,"selectedAnswer":"B"},{"questionId":2,"selectedAnswer":"C"},
 {"questionId":3,"selectedAnswer":"A"},{"questionId":4,"selectedAnswer":"D"},
 {"questionId":5,"selectedAnswer":"C"},{"questionId":6,"selectedAnswer":"B"},
 {"questionId":7,"selectedAnswer":"A"},{"questionId":8,"selectedAnswer":"B"},
 {"questionId":9,"selectedAnswer":"B"},{"questionId":10,"selectedAnswer":"C"},
 {"questionId":11,"selectedAnswer":"B"},
 {"questionId":13,"selectedAnswer":"C"},{"questionId":14,"selectedAnswer":"B"},
 {"questionId":15,"selectedAnswer":"A"},{"questionId":16,"selectedAnswer":"A"}]}'

echo "--- Assessments"
check "list assessments"            200 '"title":"Core Java"' "$API/assessments"
check "get one assessment"          200 '"totalMarks":30'     "$API/assessments/1"
check "missing assessment"          404 'was not found'       "$API/assessments/9999"
check "id is not a number"          400 'not a valid value'   "$API/assessments/abc"
check "get questions"               200 '"optionD"'           "$API/assessments/1/questions"
if [[ "$body" == *questionText* && "$body" != *correctAnswer* ]]; then
  passed=$((passed + 1)); echo "ok    correct answer is not exposed"
else failed=$((failed + 1)); echo "FAIL  correct answer is exposed, or no questions came back"; fi

echo "--- Submit"
check "empty submission scores 0"   201 '"marksObtained":0'   -d '{"associateId":101,"answers":[]}' "$API/assessments/1/submit"
check "mixed answers score 17 of 30" 201 '"scorePercentage":56.67' -d "$MIXED" "$API/assessments/1/submit"
RESULT=$(field assessmentResultId)
check "unknown question id"         400 'does not belong'     -d '{"associateId":101,"answers":[{"questionId":9999,"selectedAnswer":"A"}]}' "$API/assessments/1/submit"
check "duplicate answer"            400 'more than once'      -d '{"associateId":101,"answers":[{"questionId":1,"selectedAnswer":"A"},{"questionId":1,"selectedAnswer":"B"}]}' "$API/assessments/1/submit"
check "option E"                    400 'Use one of'          -d '{"associateId":101,"answers":[{"questionId":1,"selectedAnswer":"E"}]}' "$API/assessments/1/submit"
check "missing fields"              400 'Associate id is required' -d '{}' "$API/assessments/1/submit"
check "unknown associate"           404 'Associate 9999'      -d '{"associateId":9999,"answers":[]}' "$API/assessments/1/submit"
check "submit to missing assessment" 404 'Assessment 9999'    -d '{"associateId":101,"answers":[]}' "$API/assessments/9999/submit"

echo "--- Results"
check "get result"                  200 '"topicResults"'      "$API/assessments/results/$RESULT"
check "results of an associate"     200 "\"assessmentResultId\":$RESULT" "$API/assessments/results?associateId=101"
check "weak topics of a result"     200 '"topic":"Collections"' "$API/assessments/results/$RESULT/weak-topics"
check "missing result"              404 'was not found'       "$API/assessments/results/999999"

echo "--- Skill gap"
check "picker options"              200 '"associates"'        "$API/skill-gaps/options"
check "Java gap 4 - 2 = 2"          200 '"skillName":"Java","requiredLevel":4,"currentLevel":2,"skillGap":2,"category":"STRUCTURED_PRACTICE"' "$API/skill-gaps/101/201"
check "level above requirement"     200 '"skillGap":-1,"category":"REQUIREMENT_MET"' "$API/skill-gaps/101/201"
check "weak topics for Member 4"    200 '"recommendation":"TOPIC_REVISION"' "$API/skill-gaps/101/201/weak-topics"
check "unknown account"             404 'Account 9999'        "$API/skill-gaps/101/9999"

echo "--- Create assessment and manage questions"
check "create assessment"           201 '"questionCount":0'   -d "{\"title\":\"Smoke test $(date +%s)\",\"durationMinutes\":10}" "$API/assessments"
NEW=$(field assessmentId)
check "submit without questions"    409 'has no questions'    -d '{"associateId":101,"answers":[]}' "$API/assessments/$NEW/submit"
check "duplicate title"             409 'already exists'      -d '{"title":"core java","durationMinutes":10}' "$API/assessments"
question() { echo "{\"assessmentId\":$NEW,\"questionText\":\"2 + 2 = ?\",\"technology\":\"Java\",\"topic\":\"$1\",\"optionA\":\"3\",\"optionB\":\"4\",\"optionC\":\"5\",\"optionD\":\"$2\",\"correctAnswer\":\"B\",\"difficultyLevel\":\"EASY\",\"marks\":2}"; }
check "create question"             201 '"topic":"Operators"' -d "$(question Operators 6)" "$API/assessment-questions"
QUESTION=$(field questionId)
check "identical options"           400 'must be different'   -d "$(question Operators 5)" "$API/assessment-questions"
check "get question"                200 '"marks":2'           "$API/assessment-questions/$QUESTION"
check "update question"             200 '"topic":"Arithmetic"' -X PUT -d "$(question Arithmetic 6)" "$API/assessment-questions/$QUESTION"
check "filter by technology, topic" 200 '"topic":"Collections"' "$API/assessment-questions?technology=java&topic=collections"
check "delete question"             204 ''                    -X DELETE "$API/assessment-questions/$QUESTION"
check "deleted question is gone"    404 'was not found'       "$API/assessment-questions/$QUESTION"

echo; echo "$passed passed, $failed failed"
[ "$failed" -eq 0 ]
