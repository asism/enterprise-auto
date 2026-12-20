
FROM maven:3.9.9-eclipse-temurin-17

USER root

ENV DEBIAN_FRONTEND=noninteractive

# Install required utilities
RUN apt-get update && apt-get install -y \
    ca-certificates \
    curl \
    gnupg \
    apt-transport-https \
    git \
    jq \
    unzip \
    && rm -rf /var/lib/apt/lists/*

# Configure Google Cloud SDK repository
RUN curl -fsSL https://packages.cloud.google.com/apt/doc/apt-key.gpg \
    | gpg --dearmor -o /usr/share/keyrings/cloud.google.gpg

RUN echo "deb [signed-by=/usr/share/keyrings/cloud.google.gpg] https://packages.cloud.google.com/apt cloud-sdk main" \
    > /etc/apt/sources.list.d/google-cloud-sdk.list

# Install GCP CLI and Kubernetes tools
RUN apt-get update && apt-get install -y \
    google-cloud-cli \
    kubectl \
    google-cloud-cli-gke-gcloud-auth-plugin \
    && rm -rf /var/lib/apt/lists/*

# Verify tools
RUN java -version && \
    mvn -version && \
    gcloud version && \
    kubectl version --client

WORKDIR /workspace

CMD ["bash"]
