# Developer Guide — UrbanSetu

## 1. About UrbanSetu

UrbanSetu is a digital-twin platform designed to represent and interact with real-world urban infrastructure through digital models and data.

### 3D Models

3D models provide the visual representation of physical infrastructure such as buildings, roads, structures, and other urban assets. These models form the visual layer of the digital twin and can be viewed, explored, and integrated with other project data.

### Digital Twin

A digital twin is a digital representation of a real-world physical asset or environment. In UrbanSetu, 3D models are combined with relevant data, properties, and interactions to create a digital representation of urban infrastructure.

The objective is to connect the **3D representation** with **real-world information and behaviour**, allowing the system to be used for visualization, monitoring, analysis, and future urban applications.

---

## 2. GitHub Setup

The UrbanSetu repository should be **forked** from:

https://github.com/yashasudupa/UrbanSetu

### Initial Setup

1. Fork the `UrbanSetu` repository to your GitHub account.
2. Clone your fork locally.
3. Configure the original repository as `upstream`.
4. Create a separate branch for each deliverable or feature.
5. Push your work to your branch.
6. Create a Pull Request to the `main` branch when the work is ready for review.

### Recommended Git Setup

```bash
git clone https://github.com/<your-username>/UrbanSetu.git
cd UrbanSetu

git remote add upstream https://github.com/yashasudupa/UrbanSetu.git

git remote -v
```

Create a working branch:

```bash
git checkout -b <your-name>/<feature-or-deliverable>
```

Example:

```bash
git checkout -b pavitra/deliverable-5
```

Push your branch:

```bash
git add .
git commit -m "Implement deliverable 5"
git push origin pavitra/deliverable-5
```

Then create a **Pull Request** from your branch to:

```text
yashasudupa/UrbanSetu → main
```

### Important

* Do **not** push directly to `main`.
* Do **not** force-push to `main`.
* Keep your work on a separate branch.
* Keep commits focused and descriptive.
* Pull the latest changes from `upstream/main` before starting new work.

```bash
git fetch upstream
git checkout main
git pull upstream main
```

Then create your new working branch.

---

## 3. Development Principle

Do not modify the existing project structure unnecessarily.

Before introducing a new dependency, changing the architecture, or moving existing files, discuss the change with the project supervisor.

All completed work should be submitted through a Pull Request for review before being merged into `main`.
