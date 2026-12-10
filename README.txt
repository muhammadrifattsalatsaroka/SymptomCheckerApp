Smart Symptom Checker & Health Companion

1. Open in Apache NetBeans
- Open the project folder (SymptomCheckerApp) in NetBeans.
- Confirm Main Class is set to: symptomchecker.LoginFrame

2. Sample Credentials
- Patient: PAT101 / pat123
- Doctor:  DOC101 / doc123

3. Gemini API Setup (Optional for Live AI)
- The app runs with offline fallback guidance even without a live API key.
- To enable live Gemini responses, get an API key from Google AI Studio and set:
  API_KEY=your_api_key_here
  inside config.txt in the project root.
- Do not commit or share your real API key in config.txt.

4. Data Files
- users.txt, records.txt, config.txt, and generated logs/reports live in the project root folder.