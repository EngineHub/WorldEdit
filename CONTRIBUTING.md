Contributing
============

Thank you for your interest in contributing to WorldEdit! We appreciate your 
effort, but to make sure that the inclusion of your patch is a smooth process, we
ask that you make note of the following guidelines. Please also read the
[EngineHub contributing guidelines](https://enginehub.org/contributing) for
general guidelines and expectations that apply to all EngineHub projects.

* **Target Java 25 for source and compilation.** Make sure to mark methods with
  ` @Override` that override methods of parent classes, or that implement
  methods of interfaces.
* **Use only spaces for indentation.** Our indents are 4-spaces long, and tabs
  are unacceptable.
* **Wrap code to a 120 column limit.** We do this to make side by side diffs
  and other such tasks easier. Ignore this guideline if it makes the code
  too unreadable.
* **Write complete Javadocs.** Do so only for public methods, and make sure
  that your `@param` and `@return` fields are not just blank. Please also 
  ensure that your prose is readable and concise.
* **Don't tag classes with @author.** Some legacy classes may have this tag,
  but we are phasing it out.


Additional Notes
----------------
If you're submitting a feature, base your code on `master` and PR against the
`master` branch. If you're submitting a bugfix, base your code on the newest
`version/*` branch, and PR against that same branch.


Checklist
---------

Before submitting, ensure your code follows WorldEdit's formatting guidelines
above and complete the checklist in the
[EngineHub contributing guidelines](https://enginehub.org/contributing).

Example
-------

This is **GOOD:**

    if (var.func(param1, param2)) {
        // do things
    }

This is **NOT GOOD:**

    if(var.func( param1, param2 ))
    {
        // do things
    }
