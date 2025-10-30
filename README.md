# Project on Graph Algorithms and Network Analysis in Java

This repository contains the implementation of the **Individual Project 3** for the course *Analysis and Design of Data and Algorithms (ADDA/EDA)*, academic year **2023–2024**.  
The goal of this project was to design, implement, and analyze algorithms based on **graph theory**, using both **directed** and **undirected weighted graphs**, and to apply them to real-world inspired problems.

All solutions were developed in **Java**, making extensive use of the **JGraphT** library for graph representation and algorithmic operations.

---

## 📘 Project Overview

This project focuses on exploring the application of **graph algorithms** to diverse scenarios such as:

- Social network analysis  
- Pathfinding and connectivity in transport networks  
- Optimization and grouping problems  
- Task scheduling with precedence constraints

Each problem was solved using efficient algorithms and object-oriented design, ensuring reusability and clear modularity.  
Data inputs are read from external files, and outputs are displayed graphically and on the console.

---

## 🧩 Exercises Implemented

### **Exercise 1 – Directed Social Network Graph**

A directed graph was modeled where vertices represent **users** and edges represent **“following” relationships**.  
Each user has:
- A username  
- An activity index (real number between 0 and 5)  
- A set of hobbies  

Each directed edge has an **interaction index** (real number between 0 and 5), representing the intensity of engagement.

Tasks implemented:
1. **Filtered Graph View:**  
   - Only includes users who follow more than three others and whose average interaction index is above 2.5.  
   - Visualized by highlighting these users and edges.
2. **Group Detection:**  
   - Identifies groups of users connected directly or through intermediaries (i.e., connected components).  
   - Each group is visualized in a distinct color.
3. **Minimum Questionnaire Set:**  
   - Determines the smallest set of users to whom surveys should be sent so that all relationships are represented (vertex cover problem).  
   - Highlighted in the visualization.
4. **Most Influential Users:**  
   - Finds the two users with the highest average interaction among their followers, restricted to those with ≥5 followers, >3 hobbies, and activity >4.  
   - Highlighted in the graph.

---

### **Exercise 2 – Theme Park Graph**

An undirected weighted graph models a theme park, where:
- Vertices represent **attractions**.  
- Edges represent **adjacency** between attractions, with associated **distance (km)** and **travel time (minutes)**.

Each attraction stores:
- Average waiting time (minutes)  
- Popularity (0–10)  
- Duration (minutes)

Tasks implemented:
1. **Shortest Path (Distance):**  
   - Determines the minimum-distance path between two attractions (Dijkstra’s algorithm).  
   - The resulting path is highlighted on the graph.
2. **Optimal Tour (Traveling Salesman):**  
   - Finds the shortest possible round trip visiting all attractions exactly once and returning to the start.  
   - The starting vertex is shown in a distinct color.
3. **Time-Constrained Visit Plan:**  
   - Generates a sequence of attractions to visit within a given time budget.  
   - Starts from the most popular attraction and repeatedly visits the most popular unvisited neighboring attraction, accounting for travel, waiting, and ride durations.  
   - Ends when no further attractions can be reached within the remaining time.  
   - Path and starting attraction are visually highlighted.

---

### **Exercise 3 – Task Scheduling Graph**

A directed acyclic graph (DAG) was used to model a set of **tasks** with **precedence constraints**.

Tasks implemented:
1. **Topological Sorting:**  
   - Produces a valid linear order of tasks respecting all precedence relationships.  
2. **Dependency Resolution:**  
   - For a selected task, determines all prerequisite tasks (direct or indirect).  
   - Visualized by coloring the target and dependencies differently.
3. **Critical Task Identification:**  
   - Finds the task(s) that are prerequisites for the largest number of other tasks (most influential nodes in the DAG).  
   - Highlighted in the visualization.

---

## ⚙️ Implementation Details

- Developed using **Java 17** and **Eclipse IDE**.  
- Graph structures and algorithms were implemented with the **JGraphT** library.  
- Each exercise is modular, with independent data reading, algorithm execution, and visualization stages.  
- Graph visualizations distinguish nodes and edges based on computed properties (color, shape, thickness, etc.).  
- Input and output handling are separated from the algorithmic logic for clarity and reusability.

> **Note:**  
> This public repository may not be fully compilable, as certain components depend on **university-provided libraries** and proprietary visualization frameworks that cannot be distributed.  
> However, all core algorithmic logic is preserved.

---

## 📊 Performance and Analysis

Although this project focuses primarily on graph manipulation and visualization rather than time complexity analysis, several exercises required attention to:
- Algorithmic efficiency (especially for shortest paths and TSP variants).  
- Proper use of graph views to avoid redundant data structures.  
- Efficient search and traversal (BFS, DFS, and Dijkstra’s algorithm).  

The project was validated through test datasets provided by the instructors, including graphs representing **Andalucía**, **Castilla-La Mancha**, and synthetic social networks.

---

## 🧭 Learning Outcomes

Through this project, the following objectives were achieved:
- Deep understanding of **graph representation and traversal**.  
- Experience with **JGraphT** and graph-based modeling in Java.  
- Ability to formalize real-world problems as graph optimization tasks.  
- Application of **shortest path**, **connected components**, **topological sorting**, and **graph coloring** techniques.  
- Improved skills in designing visual and interactive algorithmic representations.

---

## 🧾 License and Acknowledgment

This project was developed for educational purposes as part of the *Analysis and Design of Data and Algorithms* course.  
Some dependencies and code components remain **property of the University** and are **not publicly distributed**.

---

## 👤 Author

**Mario Castro García**  
Analysis and Design of Data and Algorithms – Individual Project 3 
