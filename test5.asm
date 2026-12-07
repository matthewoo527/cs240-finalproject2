set $t0, 0
coin $t0, 3       # Add 3 credits
play $t0, 2       # Test 1: some credit should remain
empty $t0, fail   # A zero balance here means failure

play $t0, 1       # Test 2: spend the last credit
empty $t0, pass   # The balance should now be zero

fail:
set $t1, 0
show $t1
quit

pass:
set $t1, 1
show $t1
quit