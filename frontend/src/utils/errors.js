export function getFriendlyError(err) {
  const message = err?.message || "Something went wrong. Please try again.";
  const lower = message.toLowerCase();

  if (lower.includes("well-formed email") || lower.includes("email")) {
    return { field: "email", message: "Please enter a valid email address." };
  }

  if (lower.includes("password")) {
    return { field: "password", message: "Please enter a valid password." };
  }

  if (lower.includes("telephone") || lower.includes("phone")) {
    return {
      field: "telephone",
      message: "Please enter a valid phone number.",
    };
  }

  if (lower.includes("username")) {
    return { field: "username", message: "Please enter a valid username." };
  }

  if (lower.includes("created_at")) {
    return {
      field: "general",
      message:
        "Account could not be created because of a database timestamp issue.",
    };
  }

  return {
    field: "general",
    message: "Request failed. Please check your details and try again.",
  };
}
