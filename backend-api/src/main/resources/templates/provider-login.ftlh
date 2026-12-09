<#import "layout.ftlh" as layout>
<@layout.page title="Cook Log In">

  <section class="hero page-section tight">
    <div class="container">
      <h1>Welcome back</h1>
      <p>Log in to manage your meal plans and see your subscribers.</p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card form-card">
        <form method="post" action="/providers/login" novalidate>
          <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" value="${email!''}">
          </div>
          <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password">
            <#if loginError??><p class="field-error" style="color:#b00020;">${loginError}</p></#if>
          </div>
          <button type="submit" class="btn btn-primary btn-block">Log in</button>
        </form>
        <p class="form-footer-text">New cook? <a href="/providers/new">Create a cook account</a></p>
      </div>
    </div>
  </section>

</@layout.page>
