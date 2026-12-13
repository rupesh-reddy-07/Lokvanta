function createEvidencePanel(reportId) {
    const panel = document.createElement("details");
    const summary = document.createElement("summary");
    const message = document.createElement("p");
    const files = document.createElement("ul");

    summary.textContent = "Complaint evidence";
    message.setAttribute("aria-live", "polite");
    panel.append(summary, message, files);

    const endpoint = "/api/reports/" + encodeURIComponent(reportId) + "/evidence";
    let loading = false;
    let loaded = false;

    panel.addEventListener("toggle", async () => {
        if (!panel.open || loading || loaded) {
            return;
        }

        loading = true;
        message.textContent = "Loading evidence…";

        try {
            const response = await fetch(endpoint);

            if (!response.ok) {
                throw new Error("Could not load evidence.");
            }

            const attachments = await response.json();

            for (const attachment of attachments) {
                const item = document.createElement("li");
                const link = document.createElement("a");

                link.href = endpoint + "/" + encodeURIComponent(attachment.id);
                link.textContent = attachment.fileName;

                item.append(link);
                files.append(item);
            }

            message.textContent = attachments.length ? "" : "No evidence was attached.";
            loaded = true;
        } catch (error) {
            message.textContent = error.message + " Close and reopen to retry.";
        } finally {
            loading = false;
        }
    });

    return panel;
}