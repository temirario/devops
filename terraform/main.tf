terraform {
  required_version = ">= 1.5.0"
  required_providers {
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = ">= 2.25.0"
    }
  }
}

provider "kubernetes" {
  config_path = "~/.kube/config"
}

variable "namespace" {
  type    = string
  default = "taskflow"
}

resource "kubernetes_namespace" "taskflow" {
  metadata {
    name = var.namespace
  }
}
