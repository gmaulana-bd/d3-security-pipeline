# D3b Security Pipeline (Java): CI/CD Demo

**Demo 4 in the AXA Secure SDLC Training (slide 34).**

This demo shows the SAST + SCA + Secret Detection security pipeline running in CI/CD via GitHub Actions. It demonstrates how AXA's policy (SSDLC-TST-03: Critical or High findings block release) is enforced as actual workflow code, not as a written rule.

## What this demo proves

When a developer pushes code containing vulnerabilities, the CI/CD pipeline:

1. Runs SAST, SCA, and Secret Scan in parallel
2. Fails the build on Critical findings (CVSS 7.0 or higher)
3. Blocks the PR merge button until issues are fixed
4. Re-runs cleanly once the developer commits a fix

This is "Shift-Left" in concrete operational form.

## What's in this folder

```
.
├── README.md                          (you are here)
├── run_security_pipeline_java.sh      (legacy local-simulation script, optional)
├── .github/
│   └── workflows/
│       └── security.yml               (the actual CI/CD pipeline)
├── pom.xml                            (Maven config with SpotBugs + FindSecBugs + Dep-Check)
├── src/
│   ├── main/java/com/axa/demo/
│   │   ├── DemoApplication.java       (Spring Boot entry point)
│   │   └── UserController.java        (DELIBERATELY VULNERABLE: SQL concatenation)
│   ├── main/resources/
│   │   └── application.properties
│   └── test/java/com/axa/demo/
│       └── DemoApplicationTest.java
└── report/                            (Dependency-Check HTML reports, generated)
```

## Two ways to run this demo

**Mode A: Local simulation (terminal, no GitHub needed)**
Use the existing shell script `run_security_pipeline_java.sh`. Runs SAST, SCA, secret scan sequentially in your terminal. Faster, no GitHub setup. Best for showing the concepts when projector is connected and time is limited.

**Mode B: Full GitHub Actions pipeline (this README)**
Push to GitHub, watch the pipeline run as parallel jobs in the Actions UI, see the PR merge button get disabled. More visual impact. Matches what slide 34 shows.

## Trainer setup (one-time, before the session)

### Step 1: Create the GitHub repo

```bash
cd d3b-java/
git init
git add .
git commit -m "Initial vulnerable code (deliberate, for training demo)"
git branch -M main
git remote add origin https://github.com/YOUR-ORG/d3b-security-pipeline.git
git push -u origin main
```

### Step 2: Create the 'fixed' branch with the corrected code

```bash
git checkout -b fixed
```

Apply these two fixes:

**Fix 1: Bump Log4j to 2.17.1 in pom.xml**

In `pom.xml`, change both Log4j entries from version `2.14.0` to `2.17.1`:

```xml
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-core</artifactId>
    <version>2.17.1</version>
</dependency>
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-api</artifactId>
    <version>2.17.1</version>
</dependency>
```

**Fix 2: Replace SQL concatenation with PreparedStatement in UserController.java**

Open `src/main/java/com/axa/demo/UserController.java` and replace the `getUser` method body with:

```java
@GetMapping("/user")
public Map<String, Object> getUser(@RequestParam String id) {
    Map<String, Object> result = new HashMap<>();
    try {
        Connection conn = DriverManager.getConnection(DB_URL, "sa", "");
        // FIXED: use PreparedStatement with parameter placeholder
        PreparedStatement stmt = conn.prepareStatement(
            "SELECT username, email FROM users WHERE id = ?"
        );
        stmt.setString(1, id);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            result.put("username", rs.getString("username"));
            result.put("email", rs.getString("email"));
        }
        rs.close();
        stmt.close();
        conn.close();
    } catch (Exception e) {
        result.put("error", e.getMessage());
    }
    return result;
}
```

Don't forget to add the import: `import java.sql.PreparedStatement;`

Commit and push the fixed branch:

```bash
git add pom.xml src/main/java/com/axa/demo/UserController.java
git commit -m "Fix: pin Log4j to 2.17.1, use PreparedStatement for SQL"
git push -u origin fixed
```

### Step 3: Configure branch protection on main (optional but recommended for demo)

In GitHub: Settings → Branches → Add rule for `main`:
- Require a pull request before merging
- Require status checks to pass before merging (select all 4 jobs: Build, SAST, SCA, Secret Scan)
- Do not allow bypassing the above settings

This is what makes the Merge button get disabled when the pipeline fails. Critical for the visual impact during the demo.

### Step 4: Verify both pipeline runs before the session

Push to main (vulnerable code) and watch the pipeline FAIL. Confirm SCA shows the Log4j CVE and SAST shows the SQL injection.

Push to fixed (corrected code) and watch the pipeline PASS. Confirm all 4 jobs go green.

**Keep both runs available** in the Actions tab. You will reference them during the demo without re-running.

## During the session (the demo flow)

Approximate timing: 5 minutes total.

### Part 1: The vulnerable push (1 min)

Open the GitHub repo in a browser. Navigate to Actions tab. Show the failed pipeline run on `main`.

Trainer speech: "A developer pushed code with two deliberate problems. SQL concatenation in the controller, and Log4j 2.14.0 in pom.xml. Let's see what the pipeline did."

### Part 2: The failed jobs (2 min)

Click into the failed pipeline run. Show the 4 parallel jobs.
- Build: green (the code still compiles)
- SAST: red (FindSecBugs detected SQL_INJECTION_JDBC at UserController.java line 32)
- SCA: red (Dependency-Check detected CVE-2021-44228, CVSS 10.0, in log4j-core 2.14.0)
- Secret Scan: green (no secrets in this repo)

Click into the SCA job. Show the log. Point at the line `CVSS score greater than or equal to 7.0 → exit 1`.

Trainer speech: "The build failed. Not because of an error. Because the policy said no Critical CVEs in production. The policy IS the code, in this YAML file."

### Part 3: The blocked PR (1 min)

Open a PR from `vulnerable-feature` to `main` (set this up beforehand). Show the status checks at the bottom of the PR: 2 red Xs. Show the Merge button: greyed out.

Trainer speech: "This is the gate. Not a written policy. Not an email. A button that physically cannot be clicked. Branch protection enforces SSDLC-TST-03."

### Part 4: The fix (1 min)

Switch to the `fixed` branch in the GitHub UI. Open the Actions tab. Show the green pipeline run.

Trainer speech: "Developer commits two fixes. Bumps Log4j to 2.17.1. Replaces SQL concatenation with PreparedStatement. Re-pushes. Same pipeline, now all four jobs green. PR is mergeable."

## What each finding teaches

| Finding | Tool | Where it appears | What the developer learns |
|---|---|---|---|
| CVE-2021-44228 (Log4Shell, CVSS 10.0) | OWASP Dep-Check | In `log4j-core 2.14.0` | Always pin dependencies, monitor CVE feeds, patch on the SLA |
| SQL_INJECTION_JDBC | SpotBugs + FindSecBugs | `UserController.java` line 32 | Use PreparedStatement, never concatenate user input into SQL |

Note: the deep secure-coding patterns (PreparedStatement, output encoding, etc.) belong to the separate AXA Secure Coding training. In this SDLC demo, the lesson is the PROCESS: the gate catches the issue, blocks the merge, forces the fix. The specific code fix is mentioned but not deep-dived.

## Troubleshooting

**The Dependency-Check job is very slow on the first run.** Normal. The NVD database is around 200MB. Subsequent runs use the cache and finish in 1-2 minutes.

**SpotBugs does not detect the SQL injection.** Check that the `<plugins>` block inside the spotbugs-maven-plugin configuration includes `findsecbugs-plugin`. Without FindSecBugs, plain SpotBugs misses many security patterns.

**The Merge button is not disabled despite a failed pipeline.** Branch protection rules are not configured. See Step 3 above. Without branch protection, GitHub does not block the merge even if checks fail.

**Gitleaks fails on a clean repo.** Gitleaks default config flags some patterns aggressively. If you see false positives, add a `.gitleaks.toml` allowlist for known-safe patterns.

## Reference

- AXA SSDLC-TST-01 (Static Security Testing)
- AXA SSDLC-DEV-02 (Secure Dependencies, SBOM)
- AXA SSDLC-DEV-03 (Secret Management)
- AXA SSDLC-TST-03 (Shift-Left Remediation)
- OWASP CI/CD Top 10 (workflow hardening)
