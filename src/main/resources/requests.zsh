###############################################
# GET all tasks
###############################################
curl -X GET "http://localhost:9090/api/tasks" \
     -H "Accept: application/json"

###############################################
# GET task by ID
###############################################
curl -X GET "http://localhost:9090/api/tasks/{id}" \
     -H "Accept: application/json"

###############################################
# CREATE a new task (POST)
###############################################
curl -X POST "http://localhost:9090/api/tasks" \
     -H "Content-Type: application/json" \
     -d '{
           "taskName": "My new task",
           "owner": "Ivan",
           "status": "Open",
           "externalId": "12345"
         }'

###############################################
# PARTIAL UPDATE (PATCH)
###############################################
curl -X PATCH "http://localhost:9090/api/tasks/{id}" \
     -H "Content-Type: application/json" \
     -d '{
           "status": "In Progress"
         }'

###############################################
# FULL UPDATE (PUT) — internally uses PATCH
###############################################
curl -X PUT "http://localhost:9090/api/tasks/{id}" \
     -H "Content-Type: application/json" \
     -d '{
           "taskName": "Updated task name",
           "owner": "Ivan",
           "status": "Done",
           "externalId": "12345"
         }'

###############################################
# DELETE task
###############################################
curl -X DELETE "http://localhost:9090/api/tasks/{id}"