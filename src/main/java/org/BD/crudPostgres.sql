CREATE TABLE Professors (
       id_profesor INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
       nom VARCHAR(30),
       cognoms VARCHAR(30)
);

CREATE TABLE ModulsProfessionals (
       id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
       nom VARCHAR(30),
       id_professor INTEGER,
       CONSTRAINT fk_professor
       FOREIGN KEY (id_professor)
       REFERENCES Professors(id_profesor)
);

CREATE TABLE Alumnes (
       id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
       nom VARCHAR(30),
       cognom VARCHAR(30),
       carrer VARCHAR(60),
       numero INTEGER,
       cp VARCHAR(10),
       progenitors TEXT[]
);
