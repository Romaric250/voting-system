# Voting system

A  Java app for a student election voting at Ashesi University. 

The UI is complete. The terminal menu is still incomplete.

## Screenshots

image.png


## How to run the terminal menu

The terminal menu is still incomplete. Open a terminal in `src/app`, then:

```
javac db/Db.java *.java
java Main
```

## How to run the window

From the same `src/app` folder:

```
javac db/Db.java *.java
java VotingApp
```

## Sign in

Use an Ashesi email and an 8-character password.

- Admin: `admin.user@ashesi.edu.gh` / `admin123`
- Voter: `ama.mensah@ashesi.edu.gh` / `ama12345`
- Voter: `kofi.voter@ashesi.edu.gh` / `voter123`


## What each class does

`User` is the shared account. It keeps the id, name, email, and password.

`Voter` is a student. A voter can vote once.

`Candidate` is a person running for a position, such as President. They also have a short bio.

`Admin` opens and closes the election. An admin does not vote. An admin can see the voters, the candidates, and the vote counts.

`Election` is the election itself. It has a title, a list of candidates, and a flag for open or closed.

`Ballot` is one choice: one position and one candidate name.

`VotingApp` is the window.

`Main` is the terminal menu. It is still incomplete.

`Db` reads and writes the text files.

## Text files

- `user.txt` — admin and voters: id, email, password, name, role
- `candidate.txt` — candidates: id, email, password, name, position, biography
- `election.txt` — one line: title, and `yes` or `no`
- `castvotes.txt` — votes: voter id, position, candidate name

## How a vote is saved

1. when the user signs in. The email and password are checked in `user.txt`.
2. The candidates are loaded from `candidate.txt`.
3. `election.txt` says if voting is open.
4. The voter picks one candidate and submits.
5. The vote is refused if voting is closed, if nothing was picked, or if that voter already has a line in `castvotes.txt`.
6. A saved vote is one new line in `castvotes.txt`.

