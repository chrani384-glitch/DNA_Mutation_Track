# DNA Mutation Tracker

## Overview

DNA Mutation Tracker is a bioinformatics desktop application developed using JavaFX and Flask. The application compares a reference DNA sequence with a mutated DNA sequence to identify and analyze genetic mutations.

The system detects different types of mutations, performs codon and amino acid analysis, and presents the results through an interactive graphical user interface with tables and charts.

## Features

- DNA sequence comparison
- Detection of substitutions
- Detection of insertions
- Detection of deletions
- Codon analysis
- Amino acid translation
- Synonymous mutation detection
- Missense mutation detection
- Nonsense mutation detection
- Frameshift mutation detection
- Mutation statistics dashboard
- Bar chart and pie chart visualization
- CSV report export
- Sample DNA sequence loading
- REST API communication between frontend and backend

## Technologies Used

### Frontend

- Java 17
- JavaFX
- Maven

### Backend

- Python
- Flask
- Flask-CORS

### Libraries

- Jackson Databind
- Apache HttpClient
- JavaFX Charts

## Project Structure

```
DNA_Mutation_Track/
│
├── backend/
│   └── app.py
│
├── frontend/
│   ├── pom.xml
│   ├── src/
│   └── target/
│
└── README.md
```

## Installation

### Backend

```bash
cd backend
pip install flask flask-cors
python app.py
```

### Frontend

```bash
cd frontend
mvn clean javafx:run
```

## Future Enhancements

- FASTA file support
- GenBank integration
- Protein sequence visualization
- Mutation hotspot identification
- PDF report generation
- Database support
- Advanced mutation analytics

## Author

Rania Lal

BS Bioinformatics

International Islamic University Islamabad (IIUI)
