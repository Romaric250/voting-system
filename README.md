# Voting system


## Files

- `src/app/` — `User`, `Voter`, `Candidate`, `Admin`, `Election`, `Ballot`, `Main`
- `src/app/db/Db.java` — save and load the CSV files
- `src/app/db/user.csv` — voters: `userID,email,password,name,role`
- `src/app/db/candidate.csv` — candidates: `userID,email,password,name,position,biography`
- `src/app/db/election.csv` — one row: `title,open` (`yes` or `no`)
- `src/app/db/castvotes.csv` — votes: `voterID,position,candidateName`
- `tasks/TASKS.md` — tasks for the team

