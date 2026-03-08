// Book API Functions

// Fetch all books from API and display in table
async function loadBooksFromAPI() {
  try {
    const response = await fetch("/books/api/all");
    const books = await response.json();

    // Get table body
    const tableBody = document.getElementById("bookTableBody");
    if (!tableBody) {
      console.error("Table body element not found");
      return;
    }

    // Clear existing rows
    tableBody.innerHTML = "";

    // Add book rows
    books.forEach((book) => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${book.id}</td>
        <td>${book.title}</td>
        <td>${book.author}</td>
        <td>${book.category ? book.category.name : "N/A"}</td>
        <td>$${book.price.toFixed(2)}</td>
        <td>
          <a href="/books/edit/${book.id}" class="btn btn-sm btn-warning">Edit</a>
          <button class="btn btn-sm btn-danger" onclick="deleteBookAPI(${book.id})">Delete</button>
          <form action="/books/add-to-cart" method="post" style="display:inline;">
            <input type="hidden" name="id" value="${book.id}">
            <input type="hidden" name="name" value="${book.title}">
            <input type="hidden" name="price" value="${book.price}">
            <button type="submit" class="btn btn-sm btn-success">Add to Cart</button>
          </form>
        </td>
      `;
      tableBody.appendChild(row);
    });
  } catch (error) {
    console.error("Error loading books:", error);
    alert("Error loading books: " + error.message);
  }
}

// Delete book via API
async function deleteBookAPI(bookId) {
  if (!confirm("Are you sure you want to delete this book?")) {
    return;
  }

  try {
    const response = await fetch(`/books/api/${bookId}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
      },
    });

    const result = await response.json();

    if (result.success) {
      alert("Book deleted successfully!");
      loadBooksFromAPI(); // Reload the list
    } else {
      alert("Error: " + result.message);
    }
  } catch (error) {
    console.error("Error deleting book:", error);
    alert("Error deleting book: " + error.message);
  }
}

// Load books on page load if API mode is enabled
document.addEventListener("DOMContentLoaded", function () {
  // Check if we should use API (by checking for data attribute or URL parameter)
  const useAPI =
    new URLSearchParams(window.location.search).get("api") === "true" ||
    document.body.dataset.useApi === "true";

  if (useAPI) {
    console.log("Loading books from API...");
    loadBooksFromAPI();
  }
});
