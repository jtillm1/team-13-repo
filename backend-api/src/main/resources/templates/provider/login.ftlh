<#import "/layout.ftlh" as l>
<@l.page title="Cook Log In">

  <section class="hero page-section tight">
    <div class="container">
      <h1>Welcome back</h1>
      <p>Log in to manage your catering profile.</p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card form-card">

        <#if notice??>
          <p style="color: var(--color-text-muted);">${notice}</p>
        </#if>

        <form method="post" action="/provider/login">

          <div class="form-group">
            <label for="email">Email</label>
            <input type="text" id="email" name="email" value="${form.email!}" placeholder="jordan@email.com" />
            <#if errors.email??><small style="color:#b00020;">${errors.email}</small></#if>
          </div>

          <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="Your password" />
            <#if errors.password??><small style="color:#b00020;">${errors.password}</small></#if>
          </div>

          <@l.formErrors />

          <button type="submit" class="btn btn-primary btn-block">Log in</button>
        </form>

        <p class="form-footer-text">New to MealShare? <a href="/provider/register">Create a provider account</a></p>
      </div>
    </div>
  </section>

</@l.page>
